# TA Office Hours

A web app for scheduling TA office hours. TAs create sessions on a weekly calendar; students sign up for them, favorite courses, and get live notifications.

- **Frontend:** React (Create React App), in `src/` and `public/`
- **Backend:** Java servlets + WebSocket on Tomcat 9, in `finalproject/`
- **Database:** MySQL, schema in `finalproject/finalproject.sql`

The whole app is served by Tomcat at `http://localhost:8080/finalproject`. The React app is built and copied into the backend's web folder, so Tomcat serves the pages and the API from one place.

## Prerequisites

- [Node.js](https://nodejs.org/) 18 or newer (includes npm)
- Java JDK 11 or newer
- [Apache Tomcat 9](https://tomcat.apache.org/download-90.cgi). Tomcat 10 and newer will **not** work: the backend uses `javax.servlet`, and those versions only support `jakarta.servlet`.
- [MySQL 8](https://dev.mysql.com/downloads/mysql/) (MySQL Workbench is handy but optional)
- Eclipse IDE for Enterprise Java and Web Developers

## 1. Clone and install

```bash
git clone https://github.com/angela-yy-wang/officehrs.git
cd officehrs
npm install
```

## 2. Set up the database

Run the schema script. It **drops and recreates** a database named `finalproject`:

```bash
mysql -u root -p < finalproject/finalproject.sql
```

(Or open `finalproject/finalproject.sql` in MySQL Workbench and run it.)

**`mysql: command not found` on macOS?** The MySQL installer doesn't add its tools to your PATH. Either run it by full path, `/usr/local/mysql/bin/mysql -u root -p < finalproject/finalproject.sql`, or add it to your PATH once:

```bash
echo 'export PATH="/usr/local/mysql/bin:$PATH"' >> ~/.zshrc && source ~/.zshrc
```

**`Access denied for user 'root'`?** The password you entered doesn't match your MySQL root password. Use the password you set when installing MySQL. That same password is the one that goes in `db.properties` in step 3.

## 3. Point the backend at your MySQL

Copy the example config and put your MySQL login in it:

```bash
cp finalproject/src/main/java/db.properties.example finalproject/src/main/java/db.properties
```

Then edit `finalproject/src/main/java/db.properties` and set `db.password` (and `db.user`, if you don't log in as `root`). Git ignores this file, so your password stays on your machine.

Alternatively, set the environment variables `DB_URL`, `DB_USER` and `DB_PASSWORD`. They override the file. In Eclipse, set them under **Run → Run Configurations… → Apache Tomcat → Environment**.

## 4. Build the frontend into the backend

From the repo root:

```bash
npm run build
cp -R build/* finalproject/src/main/webapp/
cp build/index.html finalproject/src/main/webapp/ta
cp build/index.html finalproject/src/main/webapp/student
cp build/index.html finalproject/src/main/webapp/favorites
```

The last three lines let Tomcat serve the React pages at `/finalproject/ta`, `/student` and `/favorites`, where the login page redirects. Repeat this step every time you change the React code.

## 5. Import the backend into Eclipse

Eclipse project files aren't in the repo, so create the project around the existing folder:

1. **File → New → Dynamic Web Project**.
2. Project name: `finalproject`. The name becomes the URL path, so it must be exactly this.
3. Uncheck **Use default location** and browse to the `officehrs/finalproject` folder.
4. Target runtime: **Apache Tomcat v9.0**. Choose **New Runtime…** and point it at your Tomcat 9 folder if it isn't listed.
5. Click **Next** and confirm the source folder is `src/main/java`. Click **Next** again and confirm the content directory is `src/main/webapp`. Then click **Finish**.

The MySQL driver and Gson are already in `src/main/webapp/WEB-INF/lib`, so Eclipse picks them up automatically.

## 6. Run it

1. Make sure MySQL is running.
2. Make sure nothing else is using port 8080. A second Tomcat is the usual culprit; see **Port 8080 already in use** under Troubleshooting.
3. In Eclipse, right-click the project → **Run As → Run on Server** → Tomcat v9.0.
4. Open **http://localhost:8080/finalproject** in your browser.

Use **Register** to create a TA or student account, then log in.

## Frontend-only development (`npm start`)

`npm start` runs the React dev server at http://localhost:3000/finalproject with live reload. Calendar data won't load from there, because the backend doesn't send CORS headers and the browser blocks requests from port 3000 to port 8080. Use it for layout and styling work, then rebuild (step 4) to test against the real backend.

## Troubleshooting

- **`npm start` / `npm run build` fails with `Environment key "jest/globals" is unknown`:** a TypeScript version newer than 4 got installed. Run `npm install` again from a clean checkout so it follows `package-lock.json`.
- **404 at `/finalproject`:** the Eclipse project isn't named `finalproject`, or the build wasn't copied into `src/main/webapp` (step 4).
- **Pages load but show no data / login fails:** check that MySQL is running, that you ran the schema script, and that `db.properties` (step 3) has the right password. If the backend says "Database credentials are not configured", the file is missing or in the wrong folder.
- **`Access denied for user 'root'@'localhost'` when logging in or registering, even though `db.properties` has the right password:** Eclipse is still running an older copy of `db.properties`. It doesn't see edits made outside Eclipse until you refresh. Right-click the project → **Refresh** (F5), then restart the server from the **Servers** tab. The app reads the password only once, at startup, so the restart is needed.
- **Port 8080 already in use** (Eclipse reports "Several ports (8005, 8080) required by Tomcat v9.0 Server at localhost are already in use"), **or the site shows old behavior that doesn't match your code:** another Tomcat is already running and serving its own copy of the app. Find it with:

  ```bash
  lsof -nP -iTCP:8080 -sTCP:LISTEN
  ```

  If it's a Homebrew Tomcat (`brew services list` shows `tomcat@9 started`), stop it with `brew services stop tomcat@9`. This also keeps it from starting again at login. Otherwise stop it with `kill <PID>`, using the PID from `lsof`. To run both, change the port of Eclipse's server instead: double-click the server in Eclipse's **Servers** tab and edit **Ports**. The frontend expects port 8080, though, so you'd also need to update `BACKEND_URL` in `src/services/api.js`, the WebSocket URL in `src/calendar/StudentView.js`, and the URL in `src/pages/guestView.js`, then rebuild.
- **`ClassNotFoundException: javax.servlet...`:** you're on Tomcat 10 or newer; switch to Tomcat 9.
