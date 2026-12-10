import { required, assertLocal } from '../config/environment.js';
import { request, get, entity } from './http.js';
export function login(role, phase='setup') {
  assertLocal();
  const result=request('POST','/auth/login','auth.login',null,
    {email:required(`${role}_EMAIL`),password:required(`${role}_PASSWORD`)},
    x=>!!x && typeof x.accessToken==='string' && x.accessToken.length>0 && typeof x.refreshToken==='string',phase);
  if (!result.ok) throw new Error(`Login ${role} falhou`);
  const token=result.data.accessToken;
  const me=get('/users/me','users.me',token,x=>entity(x)&&x.role===role,phase);
  if (!me.ok) throw new Error(`Perfil ${role} inválido`);
  return {token, userId:me.data.id, prefectureId:me.data.prefecture?.id};
}
