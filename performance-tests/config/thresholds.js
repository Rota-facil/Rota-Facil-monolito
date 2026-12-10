// Critérios preliminares, não SLA oficial.
export const thresholds = {
  'http_req_duration{phase:experiment}': [{threshold:'p(95)<500',abortOnFail:true,delayAbortEval:'10s'}, 'p(99)<1000'],
  'http_req_failed{phase:experiment}': [{threshold:'rate<0.01',abortOnFail:true,delayAbortEval:'5s'}],
  'checks{phase:experiment}': [{threshold:'rate>0.99',abortOnFail:true,delayAbortEval:'5s'}],
};
