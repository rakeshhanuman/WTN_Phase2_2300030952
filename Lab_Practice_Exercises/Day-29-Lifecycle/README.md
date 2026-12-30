# Day 29 - Lifecycle Methods

## Exercises covered
- All eight hooks logged
- ngOnInit loads records, ngOnChanges tracks input, ngOnDestroy clears timer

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
- [ ] Console on load
- [ ] Console after changing title
- [ ] Console after destroy
