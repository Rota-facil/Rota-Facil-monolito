import {thresholds} from '../config/thresholds.js';
import {setup,iteration} from '../helpers/workload.js';
export {setup};
export const options={scenarios:{spike:{executor:'ramping-vus',startVUs:0,stages:[{"duration": "30s", "target": 1}, {"duration": "10s", "target": 3}, {"duration": "40s", "target": 3}, {"duration": "10s", "target": 1}, {"duration": "30s", "target": 1}, {"duration": "10s", "target": 0}],gracefulRampDown:'5s',gracefulStop:'5s'}},thresholds,systemTags:['status','method','name','scenario','expected_response'],summaryTrendStats:['avg','med','p(90)','p(95)','p(99)','max']};
export default iteration;
