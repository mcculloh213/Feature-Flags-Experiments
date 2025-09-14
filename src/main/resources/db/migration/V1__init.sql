-- Flags table (JSONB for rules/variants/tags)
CREATE TABLE IF NOT EXISTS flags (
  id               BIGSERIAL PRIMARY KEY,
  flag_key         TEXT NOT NULL UNIQUE,
  enabled          BOOLEAN NOT NULL,
  default_variant  TEXT NOT NULL,
  salt             TEXT NOT NULL,
  variants         JSONB NOT NULL,
  rules            JSONB NOT NULL,
  tags             JSONB,
  created_at       TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at       TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  version          INTEGER NOT NULL DEFAULT 0
);

CREATE UNIQUE INDEX IF NOT EXISTS uk_flags_key ON flags(flag_key);

-- Optional future perf indices
-- CREATE INDEX IF NOT EXISTS idx_flags_rules_gin ON flags USING GIN (rules);
-- CREATE INDEX IF NOT EXISTS idx_flags_variants_gin ON flags USING GIN (variants);
