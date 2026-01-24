from flask import Flask, render_template, request, redirect, session, url_for
from flask_mysqldb import MySQL

# ==========================
# APP CONFIGURATION
# ==========================

app = Flask(__name__)
app.secret_key = "lifelink_secret_key"

# MySQL configuration
app.config["MYSQL_HOST"] = "localhost"
app.config["MYSQL_USER"] = "root"
app.config["MYSQL_PASSWORD"] = "tiger"
app.config["MYSQL_DB"] = "lifelink"

mysql = MySQL(app)

# ==========================
# ADMIN ROUTES (MODULE 4)
# ==========================

@app.route("/admin/dashboard")
def admin_dashboard():
    cur = mysql.connection.cursor()

    cur.execute("SELECT COUNT(*) FROM users")
    users = cur.fetchone()[0]

    cur.execute("SELECT COUNT(*) FROM drivers")
    drivers = cur.fetchone()[0]

    cur.execute("SELECT COUNT(*) FROM ambulances")
    ambulances = cur.fetchone()[0]

    cur.execute("SELECT COUNT(*) FROM bookings")
    bookings = cur.fetchone()[0]

    cur.execute("SELECT COUNT(*) FROM payments")
    payments = cur.fetchone()[0]

    cur.execute("SELECT AVG(rating) FROM feedback")
    avg_rating = cur.fetchone()[0] or 0

    cur.close()

    return render_template(
        "admin/dashboard.html",
        users=users,
        drivers=drivers,
        ambulances=ambulances,
        bookings=bookings,
        payments=payments,
        avg_rating=round(avg_rating, 1)
    )

@app.route("/")
def home():
    return redirect("/admin/dashboard")


@app.route("/admin/drivers")
def admin_drivers():
    cur = mysql.connection.cursor()
    cur.execute("SELECT * FROM drivers")
    drivers = cur.fetchall()
    cur.close()
    return render_template("admin/drivers.html", drivers=drivers)


@app.route("/admin/ambulances")
def admin_ambulances():
    cur = mysql.connection.cursor()
    cur.execute("SELECT * FROM ambulances")
    ambulances = cur.fetchall()
    cur.close()
    return render_template("admin/ambulances.html", ambulances=ambulances)


@app.route("/admin/bookings")
def admin_bookings():
    cur = mysql.connection.cursor()
    cur.execute("""
        SELECT b.id, u.name, b.status, b.payment_status, b.fare
        FROM bookings b
        JOIN users u ON b.user_id = u.id
    """)
    bookings = cur.fetchall()
    cur.close()
    return render_template("admin/bookings.html", bookings=bookings)


@app.route("/admin/payments")
def admin_payments():
    cur = mysql.connection.cursor()
    cur.execute("""
        SELECT id, booking_id, amount, status, created_at
        FROM payments
    """)
    payments = cur.fetchall()
    cur.close()
    return render_template("admin/payments.html", payments=payments)


@app.route("/admin/feedback")
def admin_feedback():
    cur = mysql.connection.cursor()
    cur.execute("""
        SELECT user_name, rating, message, created_at
        FROM feedback
    """)
    feedbacks = cur.fetchall()
    cur.close()
    return render_template("admin/feedback.html", feedbacks=feedbacks)

# ==========================
# PAYMENT ROUTES
# ==========================

@app.route("/payment/<int:booking_id>")
def payment_page(booking_id):
    cur = mysql.connection.cursor()
    cur.execute("SELECT fare FROM bookings WHERE id=%s", (booking_id,))
    fare = cur.fetchone()
    cur.close()

    if not fare:
        return render_template(
            "shared/message.html",
            title="Error",
            message="Invalid booking ID"
        )

    return render_template(
        "payment/payment.html",
        booking_id=booking_id,
        amount=fare[0]
    )


@app.route("/payment/success", methods=["POST"])
def payment_success():
    booking_id = request.form["booking_id"]
    amount = request.form["amount"]

    cur = mysql.connection.cursor()
    cur.execute("""
        INSERT INTO payments (booking_id, amount, status)
        VALUES (%s, %s, 'SUCCESS')
    """, (booking_id, amount))

    cur.execute("""
        UPDATE bookings
        SET payment_status='paid'
        WHERE id=%s
    """, (booking_id,))

    mysql.connection.commit()
    cur.close()

    return render_template("payment/payment_success.html")

# ==========================
# FEEDBACK ROUTES
# ==========================

@app.route("/feedback/submit", methods=["GET", "POST"])
def submit_feedback():
    if request.method == "POST":
        name = request.form["name"]
        rating = request.form["rating"]
        message = request.form["message"]

        cur = mysql.connection.cursor()
        cur.execute("""
            INSERT INTO feedback (user_name, rating, message)
            VALUES (%s, %s, %s)
        """, (name, rating, message))
        mysql.connection.commit()
        cur.close()

        return render_template(
            "shared/message.html",
            title="Thank You",
            message="Feedback submitted successfully"
        )

    return render_template("feedback/submit_feedback.html")

# ==========================
# RUN APP
# ==========================

if __name__ == "__main__":
    app.run(debug=True)
