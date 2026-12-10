import {page,array} from '../helpers/http.js';
export const trips=[['/trips/today?size=10','trips.today',page]];
export const personalTrips=[['/trips/my-today','trips.myToday',array]];
