##Read me


```
git tag v1.2.3
git push origin v1.2.3

```
# Deployment with Git Tags and Docker Compose (Option 2)

This project uses **Git tags** to version Docker images and deploy them via **Docker Compose**.  
Each release is tracked, reproducible, and easy to roll back.

---

## How It Works

The CI/CD pipeline automatically builds, pushes, and deploys Docker images based on Git tags.  
The deployed version is controlled through an `.env` file containing the `APP_VERSION`.

---

## Workflow Summary

| Step           | What happens                                  | Example                    |
|----------------|-----------------------------------------------|----------------------------|
| **Tag code**    | Developer tags a version                     | `git tag v1.0.0`           |
| **CI build**    | Docker image is built and pushed             | `myrepo/myapp:v1.0.0`      |
| **CI deploy**   | `.env` is updated and Docker Compose runs    | `APP_VERSION=v1.0.0`       |
| **Rollback**    | Edit `.env` to previous version and redeploy| `APP_VERSION=v0.9.0`       |

---

## `.env` Example

```env
APP_VERSION=v1.0.0