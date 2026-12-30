# Day 31 - Routing and REST Integration

## Exercises covered
- Four routes, RouterLink, RouterOutlet, dynamic route
- HttpClient with Spring Boot and MySQL, loading and errors

## How to run
This folder holds the `src` code. Create the Angular project once, then copy it in (run inside this folder):
```bash
npx -y @angular/cli@20 new app-run --defaults --skip-git --zoneless=false
rm -rf app-run/src/app
cp -r src/. app-run/src/
cd app-run
npx ng serve -o
```
On Windows use Git Bash. `app-run/` is ignored by git.

## Screenshots to add in `screenshots/`
- [ ] Student list from MySQL
- [ ] Detail route
- [ ] Add student
- [ ] Error state


The backend must be running: use Day-06 on port 8080 (it allows http://localhost:4200).
