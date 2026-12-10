import {thresholds} from '../config/thresholds.js';
import {setup,iteration} from '../helpers/workload.js';
export {setup};
export const options={scenarios:{breakpoint:{executor:'ramping-vus',startVUs:0,stages:[{"duration": "1m", "target": 1}, {"duration": "2m", "target": 2}, {"duration": "2m", "target": 3}, {"duration": "1m", "target": 0}],gracefulRampDown:'5s',gracefulStop:'5s'}},thresholds,systemTags:['status','method','name','scenario','expected_response'],summaryTrendStats:['avg','med','p(90)','p(95)','p(99)','max']};
export default iteration;
