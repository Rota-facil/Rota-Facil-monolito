import {setup,smoke} from '../helpers/workload.js';
export {setup};
export const options={vus:1,iterations:1,systemTags:['status','method','name','scenario','expected_response'],thresholds:{'checks{phase:experiment}':['rate==1'],'http_req_failed{phase:experiment}':['rate==0']}};
export default smoke;
