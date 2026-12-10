-- Rebuild geographic coordinates from their authoritative latitude/longitude fields.
UPDATE institutions_tb
SET geom = ST_SetSRID(ST_MakePoint(longitude, latitude), 4326)::geography
WHERE latitude BETWEEN -90 AND 90 AND longitude BETWEEN -180 AND 180;

UPDATE board_points_tb
SET geom = ST_SetSRID(ST_MakePoint(longitude, latitude), 4326)::geography
WHERE latitude BETWEEN -90 AND 90 AND longitude BETWEEN -180 AND 180;

UPDATE trips_tb
SET geom = ST_SetSRID(ST_MakePoint(longitude, latitude), 4326)::geography
WHERE latitude BETWEEN -90 AND 90 AND longitude BETWEEN -180 AND 180
AND geom IS NOT NULL;
