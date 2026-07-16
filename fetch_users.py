import urllib.request
import json
import http.cookiejar

# Create a cookie jar to automatically handle cookies
cj = http.cookiejar.CookieJar()
opener = urllib.request.build_opener(urllib.request.HTTPCookieProcessor(cj))

# login
login_data = json.dumps({'email': 'admin@clinique-atlas.ma', 'password': 'Demo@2026'}).encode('utf-8')
req = urllib.request.Request('http://localhost:8080/api/auth/login', 
    data=login_data,
    headers={'Content-Type': 'application/json'})

try:
    with opener.open(req) as response:
        body = json.loads(response.read())
        print("Login successful")
        
        # Test findUsersByRole?role=DOCTOR
        req2 = urllib.request.Request('http://localhost:8080/api/user/findUsersByRole?role=DOCTOR')
        with opener.open(req2) as response2:
            body2 = json.loads(response2.read())
            print("\nFind users by role DOCTOR:")
            print(json.dumps(body2, indent=2))
except Exception as e:
    print("Error:", e)
    if hasattr(e, 'read'):
        print(e.read())
