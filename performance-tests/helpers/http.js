import http from 'k6/http';
import { check } from 'k6';
import { BASE } from '../config/environment.js';
export function request(method, path, name, token, payload, validate, phase='experiment', status=200) {
  if (!path.startsWith('/') || path.startsWith('//')) throw new Error('Caminho inválido');
  const tags = {name, endpoint:name, phase};
  const headers = {Accept:'application/json'};
  if (token) headers.Authorization = `Bearer ${token}`;
  if (payload) headers['Content-Type'] = 'application/json';
  const r = http.request(method, BASE+path, payload ? JSON.stringify(payload) : null,
    {headers,tags,redirects:0,timeout:'5s',responseCallback:http.expectedStatuses(status)});
  let data = null;
  try { data = r.json(); } catch (_) { /* PDF ou resposta inválida */ }
  const ok = check(r, {[`${name}: HTTP esperado`]: x=>x.status===status,
    [`${name}: contrato`]: x=>x.status===status && validate(data,x)},tags);
  return {ok,data};
}
export const object = x => x !== null && typeof x==='object' && !Array.isArray(x);
export const array = x => Array.isArray(x);
export const page = x => object(x) && Array.isArray(x.content);
export const entity = x => object(x) && typeof x.id==='string';
export function get(path,name,token,validate=object,phase='experiment') {
  return request('GET',path,name,token,null,validate,phase);
}
