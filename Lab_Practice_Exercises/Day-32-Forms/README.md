# Day 32 - Angular Forms

## Exercises covered
- Template-driven form (/add-student)
- Reactive form (/reactive)
- Required, MinLength, Email, Pattern, Min, Max, messages
- Submit to Spring Boot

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
- [ ] Validation messages
- [ ] Successful submit


The backend must be running: use Day-06 on port 8080 (it allows http://localhost:4200).
