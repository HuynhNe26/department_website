from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    database_url: str = "postgresql+psycopg://postgres:postgres@localhost:5432/department_rental"
    app_name: str = "department-rag-agent"
    embedding_dimensions: int = 384

    model_config = SettingsConfigDict(env_file=".env", env_prefix="AI_AGENT_", extra="ignore")


settings = Settings()
