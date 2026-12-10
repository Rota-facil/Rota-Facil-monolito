import {get,page,array,entity} from '../helpers/http.js';
export const management = [
 ['/users/students?size=10','users.students',page], ['/users/drivers','users.drivers',array],
 ['/vehicles','vehicles.list',array], ['/places/institutions?size=10','institutions.list',page],
 ['/places/board-points?size=10','boardpoints.list',page], ['/users/me','users.me',entity], ['/audit?size=10','audit.list',page]
];
