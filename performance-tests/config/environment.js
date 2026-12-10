export const BASE = 'http://127.0.0.1:8080';
export function required(key) {
  const value = __ENV[key];
  if (!value) throw new Error(`Variável obrigatória: ${key}`);
  return value;
}
export function assertLocal() {
  if (__ENV.BASE_URL && __ENV.BASE_URL !== BASE) throw new Error('Somente ambiente local.');
  if (__ENV.LOCAL_ISOLATED !== 'yes') throw new Error('Confirme isolamento local e autorização antes de executar.');
}
export const uuid = value => typeof value === 'string' && /^[0-9a-f]{8}-(?:[0-9a-f]{4}-){3}[0-9a-f]{12}$/i.test(value);
