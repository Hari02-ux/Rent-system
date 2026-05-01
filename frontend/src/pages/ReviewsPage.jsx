import { useEffect, useState } from "react";
import { getAssetReviews } from "../services/api";

export default function ReviewsPage({ assets }) {
  const [selectedAssetId, setSelectedAssetId] = useState("");
  const [reviews, setReviews] = useState([]);

  useEffect(() => {
    if (!selectedAssetId) {
      setReviews([]);
      return;
    }
    getAssetReviews(selectedAssetId).then(setReviews).catch(() => setReviews([]));
  }, [selectedAssetId]);

  return (
    <section>
      <div className="section-heading">
        <div>
          <p className="eyebrow">Reputation</p>
          <h2>Reviews and Ratings</h2>
        </div>
        <select value={selectedAssetId} onChange={(e) => setSelectedAssetId(e.target.value)}>
          <option value="">Choose an asset</option>
          {assets.map((asset) => (
            <option key={asset.id} value={asset.id}>
              {asset.name}
            </option>
          ))}
        </select>
      </div>

      <div className="review-list">
        {reviews.length === 0 ? <p className="panel">No reviews for the selected asset yet.</p> : null}
        {reviews.map((review) => (
          <article key={review.id} className="panel review-card">
            <div className="review-head">
              <strong>{review.reviewerName}</strong>
              <span>{review.rating}/5</span>
            </div>
            <p>{review.comment}</p>
            <small>Reviewed user: {review.reviewedUserName}</small>
          </article>
        ))}
      </div>
    </section>
  );
}
