import { useEffect, useState } from "react";
import FullCalendar from "@fullcalendar/react";
import dayGridPlugin from "@fullcalendar/daygrid";
import interactionPlugin from "@fullcalendar/interaction";
import timeGridPlugin from "@fullcalendar/timegrid";
import { createBooking, getAvailability, getBookings, getOwnerBookings } from "../services/api";

function formatInr(value) {
  return new Intl.NumberFormat("en-IN", {
    style: "currency",
    currency: "INR",
    maximumFractionDigits: 2
  }).format(Number(value ?? 0));
}

export default function BookingsPage({ assets, user }) {
  const [selectedAssetId, setSelectedAssetId] = useState("");
  const [assetSearch, setAssetSearch] = useState("");
  const [startDate, setStartDate] = useState("");
  const [endDate, setEndDate] = useState("");
  const [events, setEvents] = useState([]);
  const [bookings, setBookings] = useState([]);
  const [ownerBookings, setOwnerBookings] = useState([]);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [submitting, setSubmitting] = useState(false);
  const canSeeOwnerBookings = user?.roles?.includes("OWNER") || user?.roles?.includes("ADMIN");
  const filteredAssets = assets.filter((asset) => {
    const query = assetSearch.trim().toLowerCase();
    if (!query) {
      return true;
    }
    return (
      asset.name.toLowerCase().includes(query) ||
      asset.location.toLowerCase().includes(query) ||
      asset.category.toLowerCase().includes(query)
    );
  });

  function loadBookings() {
    getBookings().then(setBookings).catch(() => setBookings([]));
    if (canSeeOwnerBookings) {
      getOwnerBookings().then(setOwnerBookings).catch(() => setOwnerBookings([]));
    } else {
      setOwnerBookings([]);
    }
  }

  useEffect(() => {
    loadBookings();
  }, [canSeeOwnerBookings]);

  useEffect(() => {
    if (!selectedAssetId) {
      setEvents([]);
      return;
    }
    getAvailability(selectedAssetId)
      .then((data) =>
        setEvents(
          data.events.map((event) => ({
            title: event.title,
            start: event.start,
            end: event.end,
            color: event.status === "DISPUTED" ? "#b91c1c" : "#1d4ed8"
          }))
        )
      )
      .catch(() => setEvents([]));
  }, [selectedAssetId]);

  async function handleBooking(event) {
    event.preventDefault();
    setMessage("");
    setError("");

    if (!selectedAssetId || !startDate || !endDate) {
      setError("Choose an asset, start date, and end date.");
      return;
    }

    setSubmitting(true);
    try {
      const booking = await createBooking(selectedAssetId, startDate, endDate);
      setMessage(`Booking confirmed for ${booking.assetName} from ${booking.startDate} to ${booking.endDate}.`);
      setStartDate("");
      setEndDate("");
      loadBookings();
      const data = await getAvailability(selectedAssetId);
      setEvents(
        data.events.map((calendarEvent) => ({
          title: calendarEvent.title,
          start: calendarEvent.start,
          end: calendarEvent.end,
          color: calendarEvent.status === "DISPUTED" ? "#b91c1c" : "#1d4ed8"
        }))
      );
    } catch (requestError) {
      setError(requestError?.response?.data?.message ?? "Booking failed. Try different dates.");
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <section>
      <div className="section-heading">
        <div>
          <p className="eyebrow">Scheduling</p>
          <h2>Conflict-Aware Booking Calendar</h2>
        </div>
        <div className="booking-picker">
          <input
            value={assetSearch}
            onChange={(e) => setAssetSearch(e.target.value)}
            placeholder="Search asset for booking..."
          />
          <select value={selectedAssetId} onChange={(e) => setSelectedAssetId(e.target.value)}>
            <option value="">Choose an asset</option>
            {filteredAssets.map((asset) => (
              <option key={asset.id} value={asset.id}>
                {asset.name} - {asset.location}
              </option>
            ))}
          </select>
        </div>
      </div>

      <div className="panel booking-form-panel">
        <h3>Create Booking</h3>
        <form className="booking-form" onSubmit={handleBooking}>
          <label>
            Start date
            <input type="date" value={startDate} onChange={(e) => setStartDate(e.target.value)} />
          </label>
          <label>
            End date
            <input type="date" value={endDate} onChange={(e) => setEndDate(e.target.value)} />
          </label>
          <button className="primary-button" type="submit" disabled={submitting}>
            {submitting ? "Creating booking..." : "Book Asset"}
          </button>
        </form>
        {message ? <p className="success-text">{message}</p> : null}
        {error ? <p className="error-text">{error}</p> : null}
      </div>

      <div className="panel calendar-panel">
        <FullCalendar
          plugins={[dayGridPlugin, interactionPlugin, timeGridPlugin]}
          initialView="dayGridMonth"
          height="auto"
          events={events}
        />
      </div>

      <div className="panel">
        <h3>My Bookings</h3>
        <div className="review-list">
          {bookings.length === 0 ? <p>No bookings yet.</p> : null}
          {bookings.map((booking) => (
            <article key={booking.id} className="booking-item">
              <div className="review-head">
                <strong>{booking.assetName}</strong>
                <span>{booking.status}</span>
              </div>
              <p>
                {booking.startDate} to {booking.endDate}
              </p>
              <small>
                Rental {formatInr(booking.bookingAmount)} | Deposit {formatInr(booking.depositAmount)}
              </small>
            </article>
          ))}
        </div>
      </div>

      {canSeeOwnerBookings ? (
        <div className="panel">
          <h3>Bookings On My Assets</h3>
          <div className="review-list">
            {ownerBookings.length === 0 ? <p>No renters have booked your assets yet.</p> : null}
            {ownerBookings.map((booking) => (
              <article key={booking.id} className="booking-item">
                <div className="review-head">
                  <strong>{booking.assetName}</strong>
                  <span>{booking.status}</span>
                </div>
                <p>
                  Renter: {booking.renterName}
                </p>
                <p>
                  {booking.startDate} to {booking.endDate}
                </p>
                <small>
                  Rental {formatInr(booking.bookingAmount)} | Deposit {formatInr(booking.depositAmount)}
                </small>
              </article>
            ))}
          </div>
        </div>
      ) : null}
    </section>
  );
}
