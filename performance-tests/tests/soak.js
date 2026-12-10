import {thresholds} from '../config/thresholds.js';
import {setup,iteration} from '../helpers/workload.js';
export {setup};
export const options={scenarios:{soak:{executor:'ramping-vus',startVUs:0,stages:[{"duration": "30s", "target": 2}, {"duration": "20m", "target": 2}, {"duration": "30s", "target": 0}],gracefulRampDown:'5s',gracefulStop:'5s'}},thresholds,systemTags:['status','method','name','scenario','expected_response'],summaryTrendStats:['avg','med','p(90)','p(95)','p(99)','max']};
export default iteration;
