# GenuineCheck – fixes and setup notes

## Changes in this revision
- Product registration now creates and displays the selected QR code and/or Code 128 barcode.
- Both generated codes contain the unique product code plus its HMAC signature, so the scan screen can read both values.
- Camera scans split the code payload before calling the verification API.
- Manual, successful, failed, and offline scan attempts are saved to the local Room scan history.
- Brand portal entry refreshes the manufacturer's approval status from the API instead of trusting only an old cached status.
- Android API base URL is configurable through the Gradle property `API_BASE_URL`.
- Backend product records are written to `backend/storage/products_db.json` so they survive ordinary server restarts.
- Product registration now requires an authenticated, approved brand account.
- Removed the unsafe in-app self-approval testing panel from the manufacturer status screen.
- Admin application/approval endpoints require the `X-Admin-Key` header configured through `GENUINECHECK_ADMIN_KEY`.
- The backend no longer labels an unregistered code as authentic merely because a signature can be calculated.

## Run locally
1. Open this folder in Android Studio.
2. Let Gradle sync finish.
3. Start the FastAPI backend from the `backend` folder:
   `python -m uvicorn app.main:app --host 0.0.0.0 --port 5000 --reload`
4. Connect the Android phone with USB debugging enabled.
5. Run:
   `adb reverse tcp:5000 tcp:5000`
6. Build and run the Android app. The default API URL is `http://127.0.0.1:5000/`.

## Configure a cloud backend
After deploying the FastAPI service and obtaining its HTTPS URL, build the app with:
`./gradlew assembleDebug -PAPI_BASE_URL=https://YOUR-API-DOMAIN/`

Set `GENUINECHECK_SECRET_KEY` and `GENUINECHECK_ADMIN_KEY` to separate long random values in the cloud service's environment variables. Do not use the development fallback key for a public deployment. Admin approval requests must include `X-Admin-Key: YOUR_ADMIN_KEY`.

**Important persistence requirement:** this project's user accounts and product records currently use JSON files under `backend/storage`. A cloud host with an ephemeral filesystem can lose those records when it restarts or redeploys. Mount persistent storage at the backend `storage` directory or migrate the data to a managed database before relying on it for real users. A cloud URL has not been provisioned in this source package; deployment and URL configuration still need to be completed.

## First launch after extracting this ZIP
For safety, copied backend bearer-token sessions were cleared and the previously uploaded licence image was excluded. The saved brand account record remains; log in again to issue a fresh backend token. If a licence review needs to be repeated, upload the document again.

## Verification limitation
The backend Python sources were syntax-checked. An Android Gradle build could not be run in this environment because the Gradle distribution download was blocked by unavailable network access. Please run `Build > Make Project` in Android Studio and share the first error, if any, for a final build-specific correction.

## Security note
The HMAC key is only a development fallback. Do not publish it or use it in a production authenticity system. A QR/barcode proves only that its encoded data can be read; it does not by itself prove that a physical product is genuine.
