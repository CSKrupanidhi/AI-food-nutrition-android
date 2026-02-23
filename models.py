from pydantic import BaseModel


class UserProfile(BaseModel):
    age: int
    conditions: list[str] = []
    goals: list[str] = []


class BarcodeRequest(BaseModel):
    barcode: str
    user_profile: UserProfile | None = None