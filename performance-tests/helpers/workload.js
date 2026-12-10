import {sleep} from 'k6';
import exec from 'k6/execution';
import {login} from './auth.js';
import {get,entity,array,object} from './http.js';
import {uuid,assertLocal} from '../config/environment.js';
import {management} from '../scenarios/management.js';
import {dashboard} from '../scenarios/dashboard.js';
import {routes} from '../scenarios/routes.js';
import {trips,personalTrips} from '../scenarios/trips.js';
import {notifications} from '../scenarios/notifications.js';
import {skippedDetails} from './metrics.js';
const base=[...dashboard,...management,...routes,...trips,...notifications];
const detailMap={'vehicles.list':['/vehicles/','vehicles.detail'], 'institutions.list':['/places/institutions/','institutions.detail'], 'boardpoints.list':['/places/board-points/','boardpoints.detail'], 'routes.list':['/routes/','routes.detail'], 'trips.today':['/trips/','trips.detail']};
export function setup(){
  assertLocal();
  const admin=login('ADMIN');
  const data={admin,details:[]};
  for(const [path,name,validate] of base){
    const r=get(path,name,admin.token,validate,'setup');
    if(!r.ok) throw new Error(`Pré-validação falhou: ${name}`);
    if(detailMap[name]){
      const items=Array.isArray(r.data)?r.data:r.data.content;
      const id=items?.[0]?.id;
      if(uuid(id)) data.details.push({path:detailMap[name][0]+id,name:detailMap[name][1]});
      else {skippedDetails.add(1); console.warn(`Sem registro para ${name}`);}
    }
  }
  for(const d of data.details) if(!get(d.path,d.name,admin.token,entity,'setup').ok) throw new Error(`Detalhe inválido: ${d.name}`);
  for(const role of ['STUDENT','DRIVER','SUPERUSER']) if(__ENV[`${role}_EMAIL`]){
    const user=login(role); data[role]=user;
    if(role==='SUPERUSER'){
      if(!uuid(admin.prefectureId)) throw new Error('Prefeitura ADMIN ausente');
      if(!get(`/prefectures/${admin.prefectureId}/overview`,'prefectures.overview',user.token,object,'setup').ok) throw new Error('Overview inválido');
    }else{
      const r=get(personalTrips[0][0],personalTrips[0][1],user.token,array,'setup');
      if(!r.ok) throw new Error(`Viagens ${role} inválidas`);
      if(role==='DRIVER' && uuid(r.data[0]?.id)) user.tripId=r.data[0].id;
    }
  }
  return data;
}
function ensure(r,name){if(!r.ok) exec.test.abort(`Falha de contrato ou HTTP: ${name}`);}
export function iteration(data){
  // Uma operação por iteração; ritmo deliberadamente limitado.
  const tasks=base.map(([path,name,validate])=>({path,name,validate,token:data.admin.token}));
  for(const d of data.details) tasks.push({...d,validate:entity,token:data.admin.token});
  for(const role of ['STUDENT','DRIVER']) if(data[role]){
    for(const [path,name,validate] of [...personalTrips,...notifications]) tasks.push({path,name,validate,token:data[role].token});
    if(data[role].tripId) tasks.push({path:`/trips/${data[role].tripId}/students`,name:'trips.students',validate:array,token:data[role].token});
  }
  if(data.SUPERUSER) tasks.push({path:`/prefectures/${data.admin.prefectureId}/overview`,name:'prefectures.overview',validate:object,token:data.SUPERUSER.token});
  const t=tasks[(exec.vu.idInTest-1+exec.vu.iterationInScenario)%tasks.length];
  ensure(get(t.path,t.name,t.token,t.validate),t.name);
  sleep(2);
}
export function smoke(data){
  for(const [path,name,validate] of base) ensure(get(path,name,data.admin.token,validate),name);
  for(const d of data.details) ensure(get(d.path,d.name,data.admin.token,entity),d.name);
  for(const role of ['STUDENT','DRIVER']) if(data[role]){
    for(const [path,name,validate] of [...personalTrips,...notifications]) ensure(get(path,name,data[role].token,validate),name);
    if(data[role].tripId) ensure(get(`/trips/${data[role].tripId}/students`,'trips.students',data[role].token,array),'trips.students');
  }
  if(data.SUPERUSER) ensure(get(`/prefectures/${data.admin.prefectureId}/overview`,'prefectures.overview',data.SUPERUSER.token,object),'prefectures.overview');
}
