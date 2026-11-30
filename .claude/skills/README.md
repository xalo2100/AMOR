# Skills del proyecto (Claude Code)

Skills disponibles para Claude Code en este repo. Se cargan automáticamente
cuando corres `claude` dentro del proyecto.

## Replicate (buscar y correr modelos de IA)

- **replicate-find-models** — buscar modelos en Replicate (search + colecciones).
- **replicate-run-models** — ejecutar modelos vía predictions, webhooks y streaming
  (imágenes, video, audio, LLMs…).

### Requisito: token de Replicate
Estos skills llaman a la API de Replicate, que necesita un token:

1. Saca tu token en https://replicate.com/account/api-tokens
2. Expórtalo en tu terminal antes de abrir Claude Code:
   ```bash
   export REPLICATE_API_TOKEN=r8_xxx...
   ```
   (o agrégalo a tu `~/.zshrc` / `~/.bashrc` para que quede fijo).

> El token **no** se guarda en el repo. Nunca lo commitees.

### Cómo se usan
En Claude Code, pídele algo como "busca un modelo de texto-a-imagen en Replicate
y genera una imagen de X". Claude invocará el skill correspondiente.
