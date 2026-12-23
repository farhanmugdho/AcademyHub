import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Academy Hub - Pure Java web application (no JavaScript).
 * Run: javac AcademyServer.java && java AcademyServer
 * Then open http://localhost:8080
 *
 * This replaces the previous JavaScript-based static frontend so the project
 * is a Java project end-to-end.
 */
public class AcademyServer {

    // ---- Models ----
    static class Sport {
        final int id; String name; int baseFee;
        Sport(int id, String name, int baseFee) { this.id = id; this.name = name; this.baseFee = baseFee; }
    }
    static class Coach {
        final int id; String name; int experience; String skill; String specialization;
        Coach(int id, String name, int experience, String skill, String specialization) {
            this.id = id; this.name = name; this.experience = experience; this.skill = skill; this.specialization = specialization;
        }
    }
    static class Player {
        final int id; String name; int age; Integer sportId; Integer coachId;
        final List<Integer> marks = new ArrayList<>();
        Player(int id, String name, int age, Integer sportId, Integer coachId) {
            this.id = id; this.name = name; this.age = age; this.sportId = sportId; this.coachId = coachId;
        }
    }
    static class Attendance {
        final int id; int playerId; String month; int present; int absent;
        Attendance(int id, int playerId, String month, int present, int absent) {
            this.id = id; this.playerId = playerId; this.month = month; this.present = present; this.absent = absent;
        }
    }
    static class Fee {
        final int id; int playerId; String month; double amount;
        Fee(int id, int playerId, String month, double amount) {
            this.id = id; this.playerId = playerId; this.month = month; this.amount = amount;
        }
    }
    static class User {
        final String username; final String password; final String role;
        User(String username, String password, String role) { this.username = username; this.password = password; this.role = role; }
    }

    // ---- Data store (in-memory) ----
    static final Map<Integer, Sport> sports = new LinkedHashMap<>();
    static final Map<Integer, Coach> coaches = new LinkedHashMap<>();
    static final Map<Integer, Player> players = new LinkedHashMap<>();
    static final Map<Integer, Attendance> attendance = new LinkedHashMap<>();
    static final Map<Integer, Fee> fees = new LinkedHashMap<>();
    static final AtomicInteger seq = new AtomicInteger(1000);

    static final Map<String, User> USERS = new HashMap<>();
    static {
        USERS.put("admin",  new User("admin",  "Admin123",  "Administrator"));
        USERS.put("coach",  new User("coach",  "Coach123",  "Coach"));
        USERS.put("player", new User("player", "Player123", "Player"));
        USERS.put("parent", new User("parent", "Parent123", "Parent"));
    }

    // login lockout
    static final Map<String, Integer> failedAttempts = new ConcurrentHashMap<>();
    static final Map<String, Long> lockedUntil = new ConcurrentHashMap<>();
    static final int MAX_ATTEMPTS = 5;
    static final long LOCK_MS = 5 * 60 * 1000L;

    // sessions (token -> username)
    static final Map<String, String> sessions = new ConcurrentHashMap<>();

    public static void main(String[] args) throws Exception {
        seed();
        int port = 8080;
        String env = System.getenv("PORT");
        if (env != null && !env.isEmpty()) { try { port = Integer.parseInt(env); } catch (NumberFormatException ignored) {} }
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", AcademyServer::handle);
        server.setExecutor(null);
        System.out.println("Academy Hub (Java) running at http://localhost:" + port);
        server.start();
    }

    static void seed() {
        sports.put(1, new Sport(1, "Cricket", 1500));
        sports.put(2, new Sport(2, "Football", 1200));
        sports.put(3, new Sport(3, "Badminton", 1000));
        coaches.put(1, new Coach(1, "Rahim Ahmed", 8, "Batting", "Cricket"));
        coaches.put(2, new Coach(2, "Karim Hossain", 6, "Fitness", "Football"));
        Player p1 = new Player(101, "Sakib Hasan", 16, 1, 1); p1.marks.add(78); p1.marks.add(85);
        Player p2 = new Player(102, "Tamim Iqbal", 17, 2, 2); p2.marks.add(72);
        Player p3 = new Player(103, "Nabil Rahman", 15, 1, 1);
        players.put(p1.id, p1); players.put(p2.id, p2); players.put(p3.id, p3);
        attendance.put(1, new Attendance(1, 101, "April", 22, 4));
        attendance.put(2, new Attendance(2, 102, "April", 20, 6));
        fees.put(1, new Fee(1, 101, "April", 1500));
        fees.put(2, new Fee(2, 102, "April", 1200));
    }
    // ---- HTTP handling ----
    static void handle(HttpExchange ex) throws IOException {
        try {
            String method = ex.getRequestMethod();
            String path = ex.getRequestURI().getPath();
            Map<String, String> query = parseQuery(ex.getRequestURI().getRawQuery());
            String sessionUser = sessionUser(ex);

            if ("GET".equals(method) && "/".equals(path)) { redirect(ex, sessionUser != null ? "/dashboard" : "/login"); return; }
            if ("GET".equals(method) && "/login".equals(path)) { respondHtml(ex, 200, loginPage(null, null, null, query.get("error"))); return; }
            if ("POST".equals(method) && "/login".equals(path)) { handleLogin(ex); return; }
            if ("POST".equals(method) && "/logout".equals(path)) { handleLogout(ex); return; }

            // protected pages
            if (path.startsWith("/dashboard") || path.startsWith("/players") || path.startsWith("/coaches") ||
                path.startsWith("/sports") || path.startsWith("/attendance") || path.startsWith("/fees") || path.startsWith("/performance")) {
                if (sessionUser == null) { redirect(ex, "/login"); return; }
            }

            if ("GET".equals(method) && "/dashboard".equals(path)) { respondHtml(ex, 200, layout("Dashboard", "dashboard", sessionUser, dashboardContent())); return; }
            if ("GET".equals(method) && "/players".equals(path)) { respondHtml(ex, 200, layout("Players", "players", sessionUser, playersContent(query.get("q")))); return; }
            if ("POST".equals(method) && "/players/add".equals(path)) { handleAddPlayer(ex); return; }
            if ("POST".equals(method) && "/players/delete".equals(path)) { handleDeletePlayer(ex); return; }

            if ("GET".equals(method) && "/coaches".equals(path)) { respondHtml(ex, 200, layout("Coaches", "coaches", sessionUser, coachesContent())); return; }
            if ("POST".equals(method) && "/coaches/add".equals(path)) { handleAddCoach(ex); return; }
            if ("POST".equals(method) && "/coaches/delete".equals(path)) { handleDeleteCoach(ex); return; }

            if ("GET".equals(method) && "/sports".equals(path)) { respondHtml(ex, 200, layout("Sports", "sports", sessionUser, sportsContent())); return; }
            if ("POST".equals(method) && "/sports/add".equals(path)) { handleAddSport(ex); return; }
            if ("POST".equals(method) && "/sports/delete".equals(path)) { handleDeleteSport(ex); return; }

            if ("GET".equals(method) && "/attendance".equals(path)) { respondHtml(ex, 200, layout("Attendance", "attendance", sessionUser, attendanceContent())); return; }
            if ("POST".equals(method) && "/attendance/add".equals(path)) { handleAddAttendance(ex); return; }

            if ("GET".equals(method) && "/fees".equals(path)) { respondHtml(ex, 200, layout("Fees", "fees", sessionUser, feesContent())); return; }
            if ("POST".equals(method) && "/fees/add".equals(path)) { handleAddFee(ex); return; }

            if ("GET".equals(method) && "/performance".equals(path)) { respondHtml(ex, 200, layout("Performance", "performance", sessionUser, performanceContent())); return; }
            if ("POST".equals(method) && "/performance/add".equals(path)) { handleAddPerformance(ex); return; }

            if ("GET".equals(method) && "/styles.css".equals(path)) { serveStaticCss(ex); return; }

            respondHtml(ex, 404, layout("Not found", "dashboard", sessionUser, "<div class='card'><div class='card-header'><h2>Page not found</h2></div><div class='card-body'><p class='muted'>The page you requested does not exist.</p></div></div>"));
        } catch (Exception e) {
            e.printStackTrace();
            String msg = "<div class='card'><div class='card-header'><h2>Error</h2></div><div class='card-body'><p class='muted'>" + esc(String.valueOf(e.getMessage())) + "</p></div></div>";
            respondHtml(ex, 500, layout("Error", "dashboard", null, msg));
        }
    }

    static void handleLogin(HttpExchange ex) throws IOException {
        Map<String, String> form = parseForm(readBody(ex));
        String role = orEmpty(form.get("role"));
        String username = orEmpty(form.get("username")).trim();
        String password = orEmpty(form.get("password"));

        if (username.isEmpty() || password.isEmpty() || role.isEmpty()) {
            respondHtml(ex, 200, loginPage(role, username, null, "Complete all fields."));
            return;
        }

        Long until = lockedUntil.get(username);
        if (until != null) {
            if (System.currentTimeMillis() < until) {
                respondHtml(ex, 200, loginPage(role, username, null, "Account temporarily locked."));
                return;
            } else {
                lockedUntil.remove(username);
                failedAttempts.remove(username);
            }
        }

        User u = USERS.get(username);
        if (u != null && u.password.equals(password) && u.role.equals(role)) {
            failedAttempts.remove(username);
            String token = UUID.randomUUID().toString();
            sessions.put(token, username);
            ex.getResponseHeaders().add("Set-Cookie", "AH_SESSION=" + token + "; Path=/; HttpOnly; SameSite=Lax");
            redirect(ex, "/dashboard");
            return;
        }

        int attempts = failedAttempts.getOrDefault(username, 0) + 1;
        failedAttempts.put(username, attempts);
        if (attempts >= MAX_ATTEMPTS) {
            lockedUntil.put(username, System.currentTimeMillis() + LOCK_MS);
            respondHtml(ex, 200, loginPage(role, username, null, "Account locked for 5 minutes."));
        } else {
            respondHtml(ex, 200, loginPage(role, username, null, "Invalid credentials. Remaining attempts: " + (MAX_ATTEMPTS - attempts)));
        }
    }

    static void handleLogout(HttpExchange ex) throws IOException {
        String token = cookie(ex, "AH_SESSION");
        if (token != null) sessions.remove(token);
        ex.getResponseHeaders().add("Set-Cookie", "AH_SESSION=; Path=/; Max-Age=0; HttpOnly; SameSite=Lax");
        redirect(ex, "/login");
    }
    // ---- CRUD handlers ----
    static void handleAddPlayer(HttpExchange ex) throws IOException {
        Map<String, String> f = parseForm(readBody(ex));
        try {
            int id = parseInt(f.get("id"), seq.incrementAndGet());
            String name = orEmpty(f.get("name")).trim();
            int age = parseInt(f.get("age"), 0);
            if (name.isEmpty() || age < 1) { redirect(ex, "/players?err=invalid"); return; }
            Integer sportId = parseIntObj(f.get("sportId"));
            Integer coachId = parseIntObj(f.get("coachId"));
            Player p = new Player(id, name, age, sportId, coachId);
            players.put(id, p);
            redirect(ex, "/players");
        } catch (Exception e) { redirect(ex, "/players?err=invalid"); }
    }
    static void handleDeletePlayer(HttpExchange ex) throws IOException {
        Map<String, String> f = parseForm(readBody(ex));
        Integer id = parseIntObj(f.get("id"));
        if (id != null) {
            players.remove(id);
            attendance.values().removeIf(a -> a.playerId == id);
            fees.values().removeIf(fe -> fe.playerId == id);
        }
        redirect(ex, "/players");
    }

    static void handleAddCoach(HttpExchange ex) throws IOException {
        Map<String, String> f = parseForm(readBody(ex));
        try {
            int id = parseInt(f.get("id"), seq.incrementAndGet());
            String name = orEmpty(f.get("name")).trim();
            int exp = parseInt(f.get("experience"), 0);
            String skill = orEmpty(f.get("skill")).trim();
            String spec = orEmpty(f.get("specialization")).trim();
            if (name.isEmpty()) { redirect(ex, "/coaches?err=invalid"); return; }
            coaches.put(id, new Coach(id, name, exp, skill, spec));
            redirect(ex, "/coaches");
        } catch (Exception e) { redirect(ex, "/coaches?err=invalid"); }
    }
    static void handleDeleteCoach(HttpExchange ex) throws IOException {
        Map<String, String> f = parseForm(readBody(ex));
        Integer id = parseIntObj(f.get("id"));
        if (id != null) { coaches.remove(id); for (Player p : players.values()) if (id.equals(p.coachId)) p.coachId = null; }
        redirect(ex, "/coaches");
    }

    static void handleAddSport(HttpExchange ex) throws IOException {
        Map<String, String> f = parseForm(readBody(ex));
        try {
            int id = seq.incrementAndGet();
            String name = orEmpty(f.get("name")).trim();
            int fee = parseInt(f.get("baseFee"), 0);
            if (name.isEmpty()) { redirect(ex, "/sports?err=invalid"); return; }
            sports.put(id, new Sport(id, name, fee));
            redirect(ex, "/sports");
        } catch (Exception e) { redirect(ex, "/sports?err=invalid"); }
    }
    static void handleDeleteSport(HttpExchange ex) throws IOException {
        Map<String, String> f = parseForm(readBody(ex));
        Integer id = parseIntObj(f.get("id"));
        if (id != null) { sports.remove(id); for (Player p : players.values()) if (id.equals(p.sportId)) p.sportId = null; }
        redirect(ex, "/sports");
    }

    static void handleAddAttendance(HttpExchange ex) throws IOException {
        Map<String, String> f = parseForm(readBody(ex));
        try {
            Integer playerId = parseIntObj(f.get("playerId"));
            String month = orEmpty(f.get("month")).trim();
            int present = parseInt(f.get("present"), 0);
            int absent = parseInt(f.get("absent"), 0);
            if (playerId == null || !players.containsKey(playerId) || month.isEmpty()) { redirect(ex, "/attendance?err=invalid"); return; }
            int id = seq.incrementAndGet();
            attendance.put(id, new Attendance(id, playerId, month, present, absent));
            redirect(ex, "/attendance");
        } catch (Exception e) { redirect(ex, "/attendance?err=invalid"); }
    }

    static void handleAddFee(HttpExchange ex) throws IOException {
        Map<String, String> f = parseForm(readBody(ex));
        try {
            Integer playerId = parseIntObj(f.get("playerId"));
            String month = orEmpty(f.get("month")).trim();
            double amount = parseDouble(f.get("amount"), -1);
            if (playerId == null || !players.containsKey(playerId) || month.isEmpty() || amount < 0) { redirect(ex, "/fees?err=invalid"); return; }
            int id = seq.incrementAndGet();
            fees.put(id, new Fee(id, playerId, month, amount));
            redirect(ex, "/fees");
        } catch (Exception e) { redirect(ex, "/fees?err=invalid"); }
    }

    static void handleAddPerformance(HttpExchange ex) throws IOException {
        Map<String, String> f = parseForm(readBody(ex));
        try {
            Integer playerId = parseIntObj(f.get("playerId"));
            int marks = parseInt(f.get("marks"), -1);
            if (playerId == null || !players.containsKey(playerId) || marks < 0 || marks > 100) { redirect(ex, "/performance?err=invalid"); return; }
            players.get(playerId).marks.add(marks);
            redirect(ex, "/performance");
        } catch (Exception e) { redirect(ex, "/performance?err=invalid"); }
    }
    // ---- Page content ----
    static String dashboardContent() {
        double totalFees = fees.values().stream().mapToDouble(f -> f.amount).sum();
        StringBuilder sb = new StringBuilder();
        sb.append("<div class='stats-grid'>");
        sb.append(stat("Total Players", String.valueOf(players.size()), "Registered athletes"));
        sb.append(stat("Coaches", String.valueOf(coaches.size()), "Active coaching staff"));
        sb.append(stat("Sports", String.valueOf(sports.size()), "Programs available"));
        sb.append(stat("Fees Collected", money(totalFees), "Total recorded"));
        sb.append("</div>");

        sb.append("<div class='grid-2'><div class='card'><div class='card-header'><h2>Recent Players</h2><span class='muted small'>Latest roster</span></div><div class='card-body'><div class='table-wrap'><table><thead><tr><th>ID</th><th>Name</th><th>Sport</th><th>Coach</th></tr></thead><tbody>");
        int count = 0;
        List<Player> list = new ArrayList<>(players.values());
        for (int i = list.size() - 1; i >= 0 && count < 5; i--) {
            Player p = list.get(i); count++;
            sb.append("<tr><td>").append(p.id).append("</td><td>").append(esc(p.name)).append("</td><td>").append(esc(sportName(p.sportId))).append("</td><td>").append(esc(coachName(p.coachId))).append("</td></tr>");
        }
        if (count == 0) sb.append("<tr><td colspan='4' class='muted'>No players yet.</td></tr>");
        sb.append("</tbody></table></div></div></div>");

        sb.append("<div class='card'><div class='card-header'><h2>Sports Overview</h2><span class='muted small'>Enrollment</span></div><div class='card-body'><div class='table-wrap'><table><thead><tr><th>Sport</th><th>Base Fee</th><th>Players</th></tr></thead><tbody>");
        for (Sport s : sports.values()) {
            long enrolled = players.values().stream().filter(p -> Objects.equals(p.sportId, s.id)).count();
            sb.append("<tr><td>").append(esc(s.name)).append("</td><td>").append(money(s.baseFee)).append("</td><td>").append(enrolled).append("</td></tr>");
        }
        if (sports.isEmpty()) sb.append("<tr><td colspan='3' class='muted'>No sports yet.</td></tr>");
        sb.append("</tbody></table></div></div></div></div>");
        return sb.toString();
    }

    static String playersContent(String q) {
        String query = orEmpty(q).toLowerCase().trim();
        StringBuilder sb = new StringBuilder();
        sb.append("<div class='grid-2'><div class='card'><div class='card-header'><h2>Add Player</h2><span class='muted small'>Register a new athlete</span></div><div class='card-body'>");
        sb.append("<form method='post' action='/players/add' class='form-grid'>");
        sb.append(field("Player ID", "<input class='input' name='id' type='number' placeholder='e.g. 104' />"));
        sb.append(field("Full Name", "<input class='input' name='name' required placeholder='Player name' />"));
        sb.append(field("Age", "<input class='input' name='age' type='number' min='1' required placeholder='Age' />"));
        sb.append(field("Sport", sportSelect("sportId", null)));
        sb.append(field("Coach", coachSelect("coachId", null)));
        sb.append("<div class='form-actions'><button class='btn primary' type='submit'>Add Player</button><a class='btn' href='/players'>Clear</a></div>");
        sb.append("</form></div></div>");

        sb.append("<div class='card'><div class='card-header'><h2>Player Roster</h2>");
        sb.append("<form method='get' action='/players' class='inline-form'><input class='input search' name='q' placeholder='Search by name, id, sport...' value='").append(esc(q)).append("' /><button class='btn' type='submit'>Search</button></form>");
        sb.append("</div><div class='card-body'><div class='table-wrap'><table><thead><tr><th>ID</th><th>Name</th><th>Age</th><th>Sport</th><th>Coach</th><th>Latest Marks</th><th></th></tr></thead><tbody>");
        for (Player p : players.values()) {
            String blob = (p.id + " " + p.name + " " + sportName(p.sportId) + " " + coachName(p.coachId)).toLowerCase();
            if (!query.isEmpty() && !blob.contains(query)) continue;
            String latest = p.marks.isEmpty() ? "-" : String.valueOf(p.marks.get(p.marks.size()-1));
            sb.append("<tr><td>").append(p.id).append("</td><td>").append(esc(p.name)).append("</td><td>").append(p.age).append("</td><td>").append(esc(sportName(p.sportId))).append("</td><td>").append(esc(coachName(p.coachId))).append("</td><td>").append(latest).append("</td>");
            sb.append("<td><form method='post' action='/players/delete' style='margin:0'><input type='hidden' name='id' value='").append(p.id).append("'/><button class='btn danger small' type='submit'>Remove</button></form></td></tr>");
        }
        if (players.isEmpty()) sb.append("<tr><td colspan='7' class='muted'>No players found.</td></tr>");
        sb.append("</tbody></table></div></div></div></div>");
        return sb.toString();
    }

    static String coachesContent() {
        StringBuilder sb = new StringBuilder();
        sb.append("<div class='grid-2'><div class='card'><div class='card-header'><h2>Add Coach</h2><span class='muted small'>Add coaching staff</span></div><div class='card-body'>");
        sb.append("<form method='post' action='/coaches/add' class='form-grid'>");
        sb.append(field("Coach ID", "<input class='input' name='id' type='number' placeholder='e.g. 3' />"));
        sb.append(field("Full Name", "<input class='input' name='name' required placeholder='Coach name' />"));
        sb.append(field("Experience (years)", "<input class='input' name='experience' type='number' min='0' value='0' />"));
        sb.append(field("Skill / Role", "<input class='input' name='skill' placeholder='e.g. Batting' />"));
        sb.append(field("Specialization (Sport)", "<input class='input' name='specialization' placeholder='e.g. Cricket' />"));
        sb.append("<div class='form-actions'><button class='btn primary' type='submit'>Add Coach</button></div>");
        sb.append("</form></div></div>");

        sb.append("<div class='card'><div class='card-header'><h2>Coaches</h2><span class='muted small'>").append(coaches.size()).append(" total</span></div><div class='card-body'><div class='table-wrap'><table><thead><tr><th>ID</th><th>Name</th><th>Experience</th><th>Skill</th><th>Specialization</th><th></th></tr></thead><tbody>");
        for (Coach c : coaches.values()) {
            sb.append("<tr><td>").append(c.id).append("</td><td>").append(esc(c.name)).append("</td><td>").append(c.experience).append(" yrs</td><td>").append(esc(c.skill)).append("</td><td>").append(esc(c.specialization)).append("</td>");
            sb.append("<td><form method='post' action='/coaches/delete' style='margin:0'><input type='hidden' name='id' value='").append(c.id).append("'/><button class='btn danger small' type='submit'>Remove</button></form></td></tr>");
        }
        if (coaches.isEmpty()) sb.append("<tr><td colspan='6' class='muted'>No coaches yet.</td></tr>");
        sb.append("</tbody></table></div></div></div></div>");
        return sb.toString();
    }
    static String sportsContent() {
        StringBuilder sb = new StringBuilder();
        sb.append("<div class='grid-2'><div class='card'><div class='card-header'><h2>Add Sport</h2><span class='muted small'>Create a program</span></div><div class='card-body'>");
        sb.append("<form method='post' action='/sports/add' class='form-grid'>");
        sb.append(field("Sport Name", "<input class='input' name='name' required placeholder='e.g. Tennis' />"));
        sb.append(field("Base Fee", "<input class='input' name='baseFee' type='number' min='0' value='0' />"));
        sb.append("<div class='form-actions'><button class='btn primary' type='submit'>Add Sport</button></div>");
        sb.append("</form></div></div>");

        sb.append("<div class='card'><div class='card-header'><h2>Sports</h2><span class='muted small'>").append(sports.size()).append(" total</span></div><div class='card-body'><div class='table-wrap'><table><thead><tr><th>Name</th><th>Base Fee</th><th>Enrolled Players</th><th></th></tr></thead><tbody>");
        for (Sport s : sports.values()) {
            long enrolled = players.values().stream().filter(p -> Objects.equals(p.sportId, s.id)).count();
            sb.append("<tr><td>").append(esc(s.name)).append("</td><td>").append(money(s.baseFee)).append("</td><td>").append(enrolled).append("</td>");
            sb.append("<td><form method='post' action='/sports/delete' style='margin:0'><input type='hidden' name='id' value='").append(s.id).append("'/><button class='btn danger small' type='submit'>Remove</button></form></td></tr>");
        }
        if (sports.isEmpty()) sb.append("<tr><td colspan='4' class='muted'>No sports yet.</td></tr>");
        sb.append("</tbody></table></div></div></div></div>");
        return sb.toString();
    }

    static String attendanceContent() {
        StringBuilder sb = new StringBuilder();
        sb.append("<div class='grid-2'><div class='card'><div class='card-header'><h2>Record Attendance</h2><span class='muted small'>Monthly record per player</span></div><div class='card-body'>");
        sb.append("<form method='post' action='/attendance/add' class='form-grid'>");
        sb.append(field("Player", playerSelect("playerId")));
        sb.append(field("Month", "<input class='input' name='month' required placeholder='e.g. April' />"));
        sb.append(field("Present Days", "<input class='input' name='present' type='number' min='0' value='0' />"));
        sb.append(field("Absent Days", "<input class='input' name='absent' type='number' min='0' value='0' />"));
        sb.append("<div class='form-actions'><button class='btn primary' type='submit'>Save Attendance</button></div>");
        sb.append("</form></div></div>");

        sb.append("<div class='card'><div class='card-header'><h2>Attendance Records</h2><span class='muted small'>").append(attendance.size()).append(" total</span></div><div class='card-body'><div class='table-wrap'><table><thead><tr><th>Player</th><th>Month</th><th>Present</th><th>Absent</th><th>Rate</th></tr></thead><tbody>");
        List<Attendance> list = new ArrayList<>(attendance.values());
        for (int i = list.size() - 1; i >= 0; i--) {
            Attendance a = list.get(i);
            int total = a.present + a.absent;
            String rate = total == 0 ? "-" : Math.round((a.present * 100.0) / total) + "%";
            sb.append("<tr><td>").append(esc(playerName(a.playerId))).append("</td><td>").append(esc(a.month)).append("</td><td>").append(a.present).append("</td><td>").append(a.absent).append("</td><td>").append(rate).append("</td></tr>");
        }
        if (attendance.isEmpty()) sb.append("<tr><td colspan='5' class='muted'>No attendance recorded.</td></tr>");
        sb.append("</tbody></table></div></div></div></div>");
        return sb.toString();
    }

    static String feesContent() {
        double total = fees.values().stream().mapToDouble(f -> f.amount).sum();
        StringBuilder sb = new StringBuilder();
        sb.append("<div class='grid-2'><div class='card'><div class='card-header'><h2>Record Fee</h2><span class='muted small'>Track payments</span></div><div class='card-body'>");
        sb.append("<form method='post' action='/fees/add' class='form-grid'>");
        sb.append(field("Player", playerSelect("playerId")));
        sb.append(field("Month", "<input class='input' name='month' required placeholder='e.g. April' />"));
        sb.append(field("Amount", "<input class='input' name='amount' type='number' min='0' step='0.01' required placeholder='0.00' />"));
        sb.append("<div class='form-actions'><button class='btn primary' type='submit'>Save Fee</button></div>");
        sb.append("</form>");
        sb.append("<div class='fee-total'><span>Total collected</span><strong>").append(money(total)).append("</strong></div>");
        sb.append("</div></div>");

        sb.append("<div class='card'><div class='card-header'><h2>Fee Records</h2><span class='muted small'>").append(fees.size()).append(" total</span></div><div class='card-body'><div class='table-wrap'><table><thead><tr><th>Player</th><th>Sport</th><th>Month</th><th>Amount</th></tr></thead><tbody>");
        List<Fee> list = new ArrayList<>(fees.values());
        for (int i = list.size() - 1; i >= 0; i--) {
            Fee f = list.get(i);
            Player p = players.get(f.playerId);
            sb.append("<tr><td>").append(esc(playerName(f.playerId))).append("</td><td>").append(esc(p == null ? "-" : sportName(p.sportId))).append("</td><td>").append(esc(f.month)).append("</td><td>").append(money(f.amount)).append("</td></tr>");
        }
        if (fees.isEmpty()) sb.append("<tr><td colspan='4' class='muted'>No fees recorded.</td></tr>");
        sb.append("</tbody></table></div></div></div></div>");
        return sb.toString();
    }

    static String performanceContent() {
        StringBuilder sb = new StringBuilder();
        sb.append("<div class='grid-2'><div class='card'><div class='card-header'><h2>Record Performance</h2><span class='muted small'>Add marks for a player</span></div><div class='card-body'>");
        sb.append("<form method='post' action='/performance/add' class='form-grid'>");
        sb.append(field("Player", playerSelect("playerId")));
        sb.append(field("Marks (0 - 100)", "<input class='input' name='marks' type='number' min='0' max='100' required placeholder='e.g. 85' />"));
        sb.append("<div class='form-actions'><button class='btn primary' type='submit'>Save Marks</button></div>");
        sb.append("</form></div></div>");

        sb.append("<div class='card'><div class='card-header'><h2>Performance Overview</h2><span class='muted small'>Latest & average</span></div><div class='card-body'><div class='table-wrap'><table><thead><tr><th>Player</th><th>Sport</th><th>Latest</th><th>Average</th><th>Entries</th><th>Rating</th></tr></thead><tbody>");
        for (Player p : players.values()) {
            String latest = p.marks.isEmpty() ? "-" : String.valueOf(p.marks.get(p.marks.size()-1));
            String avg = "-"; String rating = "<span class='pill'>No data</span>";
            if (!p.marks.isEmpty()) {
                double a = p.marks.stream().mapToInt(Integer::intValue).average().orElse(0);
                avg = String.format(Locale.US, "%.1f", a);
                if (a >= 80) rating = "<span class='pill good'>Excellent</span>";
                else if (a >= 60) rating = "<span class='pill ok'>Good</span>";
                else if (a >= 40) rating = "<span class='pill warn'>Average</span>";
                else rating = "<span class='pill bad'>Needs work</span>";
            }
            sb.append("<tr><td>").append(esc(p.name)).append("</td><td>").append(esc(sportName(p.sportId))).append("</td><td>").append(latest).append("</td><td>").append(avg).append("</td><td>").append(p.marks.size()).append("</td><td>").append(rating).append("</td></tr>");
        }
        if (players.isEmpty()) sb.append("<tr><td colspan='6' class='muted'>No players found.</td></tr>");
        sb.append("</tbody></table></div></div></div></div>");
        return sb.toString();
    }
    // ---- HTML rendering ----
    static String layout(String title, String active, String username, String content) {
        String user = username == null ? "" : username;
        String role = username == null ? "" : (USERS.get(username) != null ? USERS.get(username).role : "");
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html lang='en'><head><meta charset='UTF-8'/><meta name='viewport' content='width=device-width, initial-scale=1.0'/>");
        sb.append("<title>").append(esc(title)).append(" | Academy Hub</title>");
        sb.append("<link rel='stylesheet' href='/styles.css'/>");
        sb.append("</head><body>");
        sb.append("<div class='app'>");
        sb.append("<aside class='sidebar'><div class='brand'><div class='brand-mark'>AH</div><div><div class='brand-name'>Academy Hub</div><div class='brand-sub'>Sports Management</div></div></div>");
        sb.append("<nav class='nav'>");
        sb.append(navItem("/dashboard", "dashboard", "Dashboard", active));
        sb.append(navItem("/players", "players", "Players", active));
        sb.append(navItem("/coaches", "coaches", "Coaches", active));
        sb.append(navItem("/sports", "sports", "Sports", active));
        sb.append(navItem("/attendance", "attendance", "Attendance", active));
        sb.append(navItem("/fees", "fees", "Fees", active));
        sb.append(navItem("/performance", "performance", "Performance", active));
        sb.append("</nav><div class='sidebar-foot'><div class='muted small'>Pure Java app (no JavaScript)</div><div class='muted small'>Data resets on restart</div></div></aside>");
        sb.append("<div class='main'><header class='topbar'><div><h1 class='page-title'>").append(esc(title)).append("</h1><p class='page-sub'>Academy Hub &mdash; Sports Performance &amp; Management</p></div>");
        sb.append("<div class='topbar-right'>");
        if (username != null) {
            sb.append("<div class='user-chip'><span class='user-name'>").append(esc(user)).append("</span><span class='muted small'>").append(esc(role)).append("</span></div>");
            sb.append("<form method='post' action='/logout' style='margin:0'><button class='btn' type='submit'>Log out</button></form>");
        }
        sb.append("</div></header>");
        sb.append("<main class='content'>").append(content).append("</main>");
        sb.append("<footer class='footer'>Built with Java (com.sun.net.httpserver). Based on the AcademyHub Java project.</footer>");
        sb.append("</div></div></body></html>");
        return sb.toString();
    }

    static String navItem(String href, String key, String label, String active) {
        String cls = key.equals(active) ? "nav-item active" : "nav-item";
        return "<a class='" + cls + "' href='" + href + "'><span class='nav-dot'></span>" + esc(label) + "</a>";
    }

    static String loginPage(String role, String username, String password, String error) {
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html lang='en'><head><meta charset='UTF-8'/><meta name='viewport' content='width=device-width, initial-scale=1.0'/>");
        sb.append("<title>Login | Academy Hub</title><link rel='stylesheet' href='/styles.css'/></head>");
        sb.append("<body class='login-body'>");
        sb.append("<div class='login-wrap'><div class='login-card'>");
        sb.append("<div class='login-brand'>ACADEMY HUB</div>");
        sb.append("<div class='login-subtitle'>Sports Performance &amp; Management System</div>");
        sb.append("<h2 class='login-heading'>Welcome Back</h2>");
        if (error != null && !error.isEmpty()) sb.append("<div class='login-error'>").append(esc(error)).append("</div>");
        sb.append("<form method='post' action='/login' class='login-form'>");
        sb.append("<label class='field'><span>Account Type</span><select class='input' name='role' required>");
        sb.append(option("", "Select Account Type", role));
        sb.append(option("Administrator", "Administrator", role));
        sb.append(option("Coach", "Coach", role));
        sb.append(option("Player", "Player", role));
        sb.append(option("Parent", "Parent", role));
        sb.append("</select></label>");
        sb.append("<label class='field'><span>Username</span><input class='input' name='username' value='").append(esc(username)).append("' placeholder='Enter Username' autocomplete='username' required/></label>");
        sb.append("<label class='field'><span>Password</span><input class='input' type='password' name='password' placeholder='Enter Password' autocomplete='current-password' required/></label>");
        sb.append("<button class='btn primary login-btn' type='submit'>SIGN IN</button>");
        sb.append("</form>");
        sb.append("<p class='login-demo muted small'>Demo: admin/Admin123, coach/Coach123, player/Player123, parent/Parent123</p>");
        sb.append("<p class='login-demo muted small'>Pure Java server-side app. No JavaScript.</p>");
        sb.append("</div></div></body></html>");
        return sb.toString();
    }

    static String option(String value, String label, String selected) {
        String sel = (value.equals(orEmpty(selected))) ? " selected" : "";
        return "<option value='" + esc(value) + "'" + sel + ">" + esc(label) + "</option>";
    }
    // ---- HTML helpers ----
    static String stat(String label, String value, String note) {
        return "<div class='stat-card'><div class='stat-label'>" + esc(label) + "</div><div class='stat-value'>" + esc(value) + "</div><div class='stat-note muted'>" + esc(note) + "</div></div>";
    }
    static String field(String label, String inputHtml) {
        return "<label class='field'><span>" + esc(label) + "</span>" + inputHtml + "</label>";
    }
    static String sportSelect(String name, Integer selected) {
        StringBuilder sb = new StringBuilder("<select class='input' name='" + esc(name) + "'><option value=''>Select sport</option>");
        for (Sport s : sports.values()) {
            String sel = (selected != null && selected == s.id) ? " selected" : "";
            sb.append("<option value='").append(s.id).append("'").append(sel).append(">").append(esc(s.name)).append("</option>");
        }
        sb.append("</select>");
        return sb.toString();
    }
    static String coachSelect(String name, Integer selected) {
        StringBuilder sb = new StringBuilder("<select class='input' name='" + esc(name) + "'><option value=''>Select coach</option>");
        for (Coach c : coaches.values()) {
            String sel = (selected != null && selected == c.id) ? " selected" : "";
            sb.append("<option value='").append(c.id).append("'").append(sel).append(">").append(esc(c.name)).append(" (").append(esc(c.specialization)).append(")</option>");
        }
        sb.append("</select>");
        return sb.toString();
    }
    static String playerSelect(String name) {
        StringBuilder sb = new StringBuilder("<select class='input' name='" + esc(name) + "' required><option value=''>Select player</option>");
        for (Player p : players.values()) {
            sb.append("<option value='").append(p.id).append("'>").append(esc(p.name)).append(" (").append(p.id).append(")</option>");
        }
        sb.append("</select>");
        return sb.toString();
    }

    static String sportName(Integer id) { if (id == null) return "-"; Sport s = sports.get(id); return s == null ? "-" : s.name; }
    static String coachName(Integer id) { if (id == null) return "-"; Coach c = coaches.get(id); return c == null ? "-" : c.name; }
    static String playerName(int id) { Player p = players.get(id); return p == null ? ("#" + id) : p.name; }
    static String money(double n) { if (n == (long) n) return "$" + String.format(Locale.US, "%,d", (long) n); return "$" + String.format(Locale.US, "%,.2f", n); }

    // ---- Embedded CSS (kept in Java so the project stays Java-only) ----
    static final String APP_CSS = """
/* Academy Hub - Pure Java project styles (served by AcademyServer.java) */
:root {
  --bg: #f5f7fb;
  --surface: #ffffff;
  --ink: #172033;
  --muted: #6b778c;
  --line: #e6e9f0;
  --brand: #1f6a5a;
  --brand-dark: #185447;
  --danger: #dc2626;
  --radius: 14px;
  --shadow: 0 8px 24px rgba(23, 32, 51, 0.06);
}
* { box-sizing: border-box; }
html, body { margin: 0; padding: 0; }
body {
  font-family: Inter, system-ui, -apple-system, Segoe UI, Roboto, Arial, sans-serif;
  background: var(--bg);
  color: var(--ink);
  line-height: 1.4;
}
a { color: inherit; text-decoration: none; }
.muted { color: var(--muted); }
.small { font-size: 12px; }

/* Layout */
.app { display: flex; min-height: 100vh; }
.sidebar {
  width: 250px; background: #182231; color: #e8edf5;
  padding: 24px 16px; display: flex; flex-direction: column; gap: 24px;
  position: sticky; top: 0; height: 100vh;
}
.brand { display: flex; align-items: center; gap: 12px; padding: 4px 8px; }
.brand-mark {
  width: 40px; height: 40px; border-radius: 10px; background: #2a9d87;
  display: grid; place-items: center; font-weight: 700; color: #fff; font-size: 14px;
}
.brand-name { font-weight: 700; font-size: 18px; }
.brand-sub { font-size: 12px; color: #9fb0c9; margin-top: 2px; }
.nav { display: flex; flex-direction: column; gap: 6px; }
.nav-item {
  display: flex; align-items: center; gap: 10px; padding: 11px 12px;
  border-radius: 10px; color: #c9d5e5; font-size: 14px; font-weight: 500;
}
.nav-item:hover { background: rgba(255,255,255,0.06); color: #fff; }
.nav-item.active { background: rgba(42,157,135,0.18); color: #fff; }
.nav-dot { width: 8px; height: 8px; border-radius: 50%; background: #6f829c; flex: 0 0 8px; }
.nav-item.active .nav-dot { background: #4fd1b5; }
.sidebar-foot { margin-top: auto; padding: 8px; display: flex; flex-direction: column; gap: 4px; }

.main { flex: 1; min-width: 0; display: flex; flex-direction: column; }
.topbar {
  background: var(--surface); border-bottom: 1px solid var(--line);
  padding: 20px 28px; display: flex; align-items: center; justify-content: space-between; gap: 16px;
  position: sticky; top: 0; z-index: 5;
}
.page-title { margin: 0; font-size: 28px; line-height: 1.2; }
.page-sub { margin: 4px 0 0; color: var(--muted); font-size: 14px; }
.topbar-right { display: flex; align-items: center; gap: 14px; }
.user-chip { text-align: right; }
.user-name { display: block; font-weight: 600; font-size: 14px; }

.content { padding: 24px 28px 32px; display: flex; flex-direction: column; gap: 20px; }
.footer { padding: 16px 28px 28px; color: var(--muted); font-size: 12px; }

/* Cards & stats */
.stats-grid { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 16px; }
.stat-card {
  background: var(--surface); border: 1px solid var(--line); border-radius: var(--radius);
  padding: 20px; box-shadow: var(--shadow);
}
.stat-label { font-size: 13px; color: var(--muted); font-weight: 600; }
.stat-value { font-size: 30px; font-weight: 700; margin-top: 8px; color: var(--ink); }
.stat-note { font-size: 12px; margin-top: 6px; }

.grid-2 { display: grid; grid-template-columns: minmax(0, 420px) minmax(0, 1fr); gap: 20px; align-items: start; }
.card {
  background: var(--surface); border: 1px solid var(--line); border-radius: var(--radius);
  box-shadow: var(--shadow); overflow: hidden;
}
.card-header {
  padding: 18px 20px; border-bottom: 1px solid var(--line);
  display: flex; align-items: center; justify-content: space-between; gap: 12px; flex-wrap: wrap;
}
.card-header h2 { margin: 0; font-size: 18px; }
.card-body { padding: 20px; }

/* Forms */
.form-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 14px; }
.field { display: flex; flex-direction: column; gap: 6px; font-size: 13px; font-weight: 600; color: #344256; }
.input {
  width: 100%; padding: 11px 12px; border: 1px solid #d7deea; border-radius: 10px;
  font: inherit; font-size: 14px; color: var(--ink); background: #fff;
}
.input:focus { outline: 2px solid rgba(31,106,90,0.15); border-color: #8fbfb3; }
select.input { cursor: pointer; }
.form-actions { grid-column: 1 / -1; display: flex; gap: 10px; margin-top: 4px; }
.inline-form { display: flex; gap: 8px; align-items: center; }
.search { min-width: 240px; }

/* Buttons */
.btn {
  display: inline-flex; align-items: center; justify-content: center; gap: 8px;
  padding: 10px 16px; border-radius: 10px; border: 1px solid #d7deea;
  background: #fff; color: var(--ink); font: inherit; font-size: 14px; font-weight: 600;
  cursor: pointer;
}
.btn:hover { background: #f7f9fc; }
.btn.primary { background: var(--brand); color: #fff; border-color: var(--brand); }
.btn.primary:hover { background: var(--brand-dark); }
.btn.danger { color: #b91c1c; border-color: #f1caca; background: #fff; }
.btn.danger:hover { background: #fef2f2; }
.btn.small { padding: 6px 10px; font-size: 12px; }

/* Table */
.table-wrap { overflow-x: auto; }
table { width: 100%; border-collapse: collapse; font-size: 14px; }
th, td { padding: 12px 10px; text-align: left; border-bottom: 1px solid var(--line); vertical-align: middle; }
th { font-size: 12px; color: var(--muted); font-weight: 700; text-transform: uppercase; letter-spacing: 0.03em; }
tbody tr:hover { background: #fafbfd; }

/* Pills */
.pill { display: inline-block; padding: 4px 10px; border-radius: 999px; font-size: 12px; font-weight: 600; background: #eef2f7; color: #556273; }
.pill.good { background: #e7f6ef; color: #1a7a55; }
.pill.ok { background: #e8f1ff; color: #2a5ea8; }
.pill.warn { background: #fff6db; color: #9a6700; }
.pill.bad { background: #fdebec; color: #c0353a; }

.fee-total {
  margin-top: 20px; padding: 16px; background: #f7faf9; border: 1px solid #dcebe6;
  border-radius: 10px; display: flex; align-items: center; justify-content: space-between;
}
.fee-total span { color: var(--muted); font-size: 14px; }
.fee-total strong { font-size: 22px; color: var(--brand); }

/* Login */
.login-body { min-height: 100vh; background: linear-gradient(180deg, #f5f7fb 0%, #eef3f8 100%); }
.login-wrap { min-height: 100vh; display: grid; place-items: center; padding: 24px; }
.login-card {
  width: 100%; max-width: 460px; background: var(--surface); border: 1px solid var(--line);
  border-radius: 20px; padding: 36px 32px; box-shadow: 0 16px 40px rgba(23,32,51,0.08);
}
.login-brand { font-size: 28px; font-weight: 800; color: var(--brand); letter-spacing: 0.02em; }
.login-subtitle { margin-top: 6px; color: var(--muted); font-size: 14px; }
.login-heading { margin: 24px 0 18px; font-size: 26px; }
.login-form { display: flex; flex-direction: column; gap: 14px; }
.login-btn { width: 100%; margin-top: 8px; padding: 13px 16px; font-size: 15px; }
.login-demo { margin: 18px 0 0; text-align: center; line-height: 1.7; }
.login-error {
  background: #fdebec; color: #b4232c; border: 1px solid #f4cfd2;
  padding: 12px 14px; border-radius: 10px; font-size: 14px; margin-bottom: 14px;
}
.java-note {
  margin-top: 16px; padding: 14px; background: #f6f8fb; border: 1px solid var(--line);
  border-radius: 10px; font-size: 13px; color: #445063; line-height: 1.6;
}
.java-note-cmd {
  margin-top: 8px; font-family: ui-monospace, SFMono-Regular, Consolas, monospace;
  background: #182231; color: #dce7f5; padding: 10px 12px; border-radius: 8px; font-size: 12px;
}

@media (max-width: 1100px) {
  .stats-grid { grid-template-columns: repeat(2, minmax(0,1fr)); }
  .grid-2 { grid-template-columns: 1fr; }
}
@media (max-width: 800px) {
  .app { flex-direction: column; }
  .sidebar { width: 100%; height: auto; position: relative; }
  .topbar { padding: 16px 18px; flex-direction: column; align-items: flex-start; }
  .content { padding: 18px; }
  .form-grid { grid-template-columns: 1fr; }
  .stats-grid { grid-template-columns: 1fr; }
  .search { min-width: 0; width: 100%; }
  .inline-form { width: 100%; flex-direction: column; align-items: stretch; }
}

""";

    // ---- utilities ----
    static String esc(Object o) {
        if (o == null) return "";
        return String.valueOf(o).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
    }
    static String orEmpty(String s) { return s == null ? "" : s; }
    static int parseInt(String s, int def) { try { return Integer.parseInt(s.trim()); } catch (Exception e) { return def; } }
    static Integer parseIntObj(String s) { try { if (s == null || s.trim().isEmpty()) return null; return Integer.parseInt(s.trim()); } catch (Exception e) { return null; } }
    static double parseDouble(String s, double def) { try { return Double.parseDouble(s.trim()); } catch (Exception e) { return def; } }

    static String readBody(HttpExchange ex) throws IOException {
        try (InputStream is = ex.getRequestBody()) { return new String(is.readAllBytes(), StandardCharsets.UTF_8); }
    }
    static Map<String, String> parseForm(String body) {
        Map<String, String> map = new HashMap<>();
        if (body == null || body.isEmpty()) return map;
        for (String pair : body.split("&")) {
            int idx = pair.indexOf('=');
            String k = idx >= 0 ? urlDecode(pair.substring(0, idx)) : urlDecode(pair);
            String v = idx >= 0 ? urlDecode(pair.substring(idx + 1)) : "";
            map.put(k, v);
        }
        return map;
    }
    static Map<String, String> parseQuery(String raw) {
        Map<String, String> map = new HashMap<>();
        if (raw == null || raw.isEmpty()) return map;
        for (String pair : raw.split("&")) {
            int idx = pair.indexOf('=');
            String k = idx >= 0 ? urlDecode(pair.substring(0, idx)) : urlDecode(pair);
            String v = idx >= 0 ? urlDecode(pair.substring(idx + 1)) : "";
            map.put(k, v);
        }
        return map;
    }
    static String urlDecode(String s) {
        try { return URLDecoder.decode(s, StandardCharsets.UTF_8); } catch (Exception e) { return s; }
    }

    static String cookie(HttpExchange ex, String name) {
        List<String> cookies = ex.getRequestHeaders().get("Cookie");
        if (cookies == null) return null;
        for (String header : cookies) {
            for (String part : header.split(";")) {
                String t = part.trim();
                int eq = t.indexOf('=');
                if (eq > 0) {
                    String k = t.substring(0, eq).trim();
                    String v = t.substring(eq + 1).trim();
                    if (name.equals(k)) return v;
                }
            }
        }
        return null;
    }
    static String sessionUser(HttpExchange ex) {
        String token = cookie(ex, "AH_SESSION");
        if (token == null) return null;
        String username = sessions.get(token);
        if (username == null) return null;
        if (!USERS.containsKey(username)) return null;
        return username;
    }

    static void respondHtml(HttpExchange ex, int status, String html) throws IOException {
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }
    static void redirect(HttpExchange ex, String location) throws IOException {
        ex.getResponseHeaders().set("Location", location);
        ex.sendResponseHeaders(302, -1);
        ex.close();
    }
    static void serveStaticCss(HttpExchange ex) throws IOException {
        byte[] bytes = APP_CSS.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/css; charset=utf-8");
        ex.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }
}
