CREATE TABLE route_interpretations_tb (
    route_interpretation_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    route_id UUID NOT NULL REFERENCES routes_tb(route_id),
    interpretation TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_route_interpretations_route_id
    ON route_interpretations_tb(route_id);
