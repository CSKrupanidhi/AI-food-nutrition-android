'''
import os
import psycopg2
from dotenv import load_dotenv

load_dotenv()

DATABASE_URL = os.getenv("DATABASE_URL")

if not DATABASE_URL:
    raise ValueError("DATABASE_URL not set")

def get_connection():
    return psycopg2.connect(DATABASE_URL)
'''
import os
import psycopg2

def get_connection():
    DATABASE_URL = os.getenv("DATABASE_URL")  # Read env variable
    
    if not DATABASE_URL:
        raise ValueError("DATABASE_URL is not set")

    return psycopg2.connect(DATABASE_URL)