# Day 33 - Angular Material and Mini Project

## Exercises covered
- Angular Material with all nine components
- Dashboard with full CRUD

## How to run
This folder holds the `src` code. Create the Angular project once, then copy it in (run inside this folder):
```bash
npx -y @angular/cli@20 new app-run --defaults --skip-git --zoneless=false
rm -rf app-run/src/app
cp -r src/. app-run/src/
cd app-run
npx ng add @angular/material@20 --defaults --skip-confirmation
npx ng serve -o
```
On Windows use Git Bash. `app-run/` is ignored by git.

## Screenshots to add in `screenshots/`
- [ ] Dashboard
- [ ] Sorting and pagination
- [ ] Add dialog
- [ ] Edit and delete


The backend must be running: use Day-06 on port 8080 (it allows http://localhost:4200).
