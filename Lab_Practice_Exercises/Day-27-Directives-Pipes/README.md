# Day 27 - Directives and Pipes

## Exercises covered
- @if, @for, @switch
- *ngIf, *ngFor, *ngSwitch
- ngClass, ngStyle
- Five built-in pipes
- Department filter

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
- [ ] All students
- [ ] Filtered by department
