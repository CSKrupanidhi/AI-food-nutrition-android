from pydantic import BaseModel
from typing import Optional,List


class UserProfile(BaseModel):
    age: int
    conditions: list[str] = []
    goals: list[str] = []


class BarcodeRequest(BaseModel):
    barcode: str
    user_profile: Optional[UserProfile] | None = None