# Environment Setup for AI Moderation

## API Key Configuration

The EPAM DIAL API key has been configured in `.env.local` which is git-ignored.

### Current Session (PowerShell)
The environment variable has been set for the current PowerShell session:
```powershell
$env:AI_MODERATION_API_KEY = "dial-vaotvxjdietgedqgim3gkrdpyut"
```

### Permanent Setup Options

#### Option 1: Using .env.local (Recommended for local development)
The `.env.local` file has been created with the API key. To use it with Maven:

```bash
# Load environment from .env.local before running
source .env.local  # Linux/Mac
# OR for PowerShell:
Get-Content .env.local | ForEach-Object {
    if ($_ -match '^([^#][^=]*)=(.*)$') {
        [System.Environment]::SetEnvironmentVariable($matches[1], $matches[2], 'Process')
    }
}

# Then run the application
mvn spring-boot:run
```

#### Option 2: Set as System Environment Variable (Windows)
For permanent setup across all sessions:

1. **User-level (Recommended)**:
   ```powershell
   [System.Environment]::SetEnvironmentVariable('AI_MODERATION_API_KEY', 'dial-vaotvxjdietgedqgim3gkrdpyut', 'User')
   ```

2. **Or via GUI**:
   - Search for "Environment Variables" in Windows
   - Click "Edit environment variables for your account"
   - Click "New" under User variables
   - Variable name: `AI_MODERATION_API_KEY`
   - Variable value: `dial-vaotvxjdietgedqgim3gkrdpyut`
   - Click OK

3. **Restart your terminal** for changes to take effect

#### Option 3: Maven Run with Environment Variable
Pass directly when running:
```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--AI_MODERATION_API_KEY=dial-vaotvxjdietgedqgim3gkrdpyut"
```

Or set in Maven command:
```bash
AI_MODERATION_API_KEY=dial-vaotvxjdietgedqgim3gkrdpyut mvn spring-boot:run
```

### IntelliJ IDEA / IDE Setup
1. Open Run/Debug Configurations
2. Select your Spring Boot configuration
3. Add environment variable:
   - Name: `AI_MODERATION_API_KEY`
   - Value: `dial-vaotvxjdietgedqgim3gkrdpyut`
4. Click Apply

### Verify Setup
Check if the API key is configured:
```bash
# PowerShell
$env:AI_MODERATION_API_KEY

# Linux/Mac
echo $AI_MODERATION_API_KEY
```

### Security Notes
- ✅ `.env.local` is git-ignored - safe from commits
- ✅ Never commit API keys to source control
- ✅ The key is loaded from environment variables in the application
- ⚠️ EPAM VPN must be connected to use DIAL API

### Testing the Setup
Once configured, start the application and submit feedback. Check the logs for:
```
AI Moderation Service initialized successfully with endpoint: https://ai-proxy.lab.epam.com/
```

If you see:
```
AI Moderation API key is not configured. Moderation will be disabled.
```
Then the environment variable is not being picked up.
