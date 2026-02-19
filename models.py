from pydantic import BaseModel
from typing import List

class UserProfile(BaseModel):
    age: int
    conditions: List[str]
    goals: List[str]

class BarcodeRequest(BaseModel):
    barcode: str
    user_profile: UserProfile