import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/LabProgram2")
public class LabProgram2 extends HttpServlet {

    // Global counters (shared by all users)
    private static int totalLoginAttempts = 0;
    private static int successfulLogins = 0;
    private static int failedLogins = 0;

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        String action = request.getParameter("action");
        if ("logout".equals(action)) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                // ✅ Calculate stay duration
                Long loginTime = (Long) session.getAttribute("loginTime");
                if (loginTime != null) {
                    long logoutTime = System.currentTimeMillis();
                    long durationMillis = logoutTime - loginTime;
                    long seconds = (durationMillis / 1000) % 60;
                    long minutes = (durationMillis / (1000 * 60)) % 60;
                    long hours = (durationMillis / (1000 * 60 * 60));

                    session.setAttribute("stayDuration",
                            String.format("%02d:%02d:%02d (hh:mm:ss)", hours, minutes, seconds));
                }

                session.invalidate(); // Destroy session after storing duration
            }
            response.sendRedirect("LabProgram2");
            return;
        }

        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("username") != null) {
            // ✅ User is logged in
            out.println("<html><head><title>Welcome</title></head><body>");
            out.println("<h2>Welcome, " + session.getAttribute("username") + "!</h2>");
            out.println("<p><a href='LabProgram2?action=logout'>Logout</a></p>");

            out.println("<h3>Session Information:</h3>");
            out.println("<p>Session ID: " + session.getId() + "</p>");
            out.println("<p>Creation Time: " + new java.util.Date(session.getCreationTime()) + "</p>");
            out.println("<p>Last Accessed Time: " + new java.util.Date(session.getLastAccessedTime()) + "</p>");

            // ✅ Show global counters
            out.println("<h3>Login Statistics (all users):</h3>");
            out.println("<p>Total login attempts: " + totalLoginAttempts + "</p>");
            out.println("<p>Successful logins: " + successfulLogins + "</p>");
            out.println("<p>Failed logins: " + failedLogins + "</p>");

            // ✅ Show login time
            Long loginTime = (Long) session.getAttribute("loginTime");
            if (loginTime != null) {
                out.println("<p>Login Time: " + new java.util.Date(loginTime) + "</p>");
            }

            out.println("</body></html>");
        } else {
            // ✅ Show login form
            out.println("<html><head><title>Login</title></head><body>");
            out.println("<h2>Login</h2>");
            out.println("<form method='post' action='LabProgram2'>");
            out.println("Username: <input type='text' name='username'><br><br>");
            out.println("Password: <input type='password' name='password'><br><br>");
            out.println("<input type='submit' value='Login'>");
            out.println("</form>");

            // ✅ Show counters on login page too
            out.println("<h3>Login Statistics (all users):</h3>");
            out.println("<p>Total login attempts: " + totalLoginAttempts + "</p>");
            out.println("<p>Successful logins: " + successfulLogins + "</p>");
            out.println("<p>Failed logins: " + failedLogins + "</p>");

            out.println("</body></html>");
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        // ✅ Increase total attempts counter
        totalLoginAttempts++;

        if (username != null && username.equals("admin") &&
            password != null && password.equals("password")) {

            // ✅ Successful login
            successfulLogins++;

            HttpSession session = request.getSession(true);
            session.setAttribute("username", username);

            // ✅ Store login timestamp
            session.setAttribute("loginTime", System.currentTimeMillis());

            response.sendRedirect("LabProgram2");
        } else {
            // ✅ Failed login
            failedLogins++;
            response.sendRedirect("LabProgram2");
        }
    }

    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        response.sendRedirect("LabProgram2");
    }
}
