import { useEffect, useState } from "react";
import { createAsset, getMyAssets, updateAsset } from "../services/api";

const emptyForm = {
  name: "",
  description: "",
  category: "TOOL",
  dailyRate: "",
  securityDeposit: "",
  location: "",
  conditionNotes: "",
  available: true
};

function formatInr(value) {
  return new Intl.NumberFormat("en-IN", {
    style: "currency",
    currency: "INR",
    maximumFractionDigits: 2
  }).format(Number(value ?? 0));
}

export default function AssetsPage({ assets, user, onAssetsChanged }) {
  const [myAssets, setMyAssets] = useState([]);
  const [editingAssetId, setEditingAssetId] = useState("");
  const [form, setForm] = useState(emptyForm);
  const [searchQuery, setSearchQuery] = useState("");
  const [categoryFilter, setCategoryFilter] = useState("ALL");
  const [locationFilter, setLocationFilter] = useState("ALL");
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [submitting, setSubmitting] = useState(false);

  const canManageAssets = user?.roles?.includes("OWNER") || user?.roles?.includes("ADMIN");
  const assetCategories = ["ALL", ...new Set(assets.map((asset) => asset.category))];
  const assetLocations = ["ALL", ...new Set(assets.map((asset) => asset.location))];
  const filteredAssets = assets.filter((asset) => {
    const query = searchQuery.trim().toLowerCase();
    const matchesQuery =
      query.length === 0 ||
      asset.name.toLowerCase().includes(query) ||
      asset.description.toLowerCase().includes(query) ||
      asset.location.toLowerCase().includes(query) ||
      asset.category.toLowerCase().includes(query);
    const matchesCategory = categoryFilter === "ALL" || asset.category === categoryFilter;
    const matchesLocation = locationFilter === "ALL" || asset.location === locationFilter;
    return matchesQuery && matchesCategory && matchesLocation;
  });

  function loadMine() {
    if (!canManageAssets) {
      setMyAssets([]);
      return;
    }
    getMyAssets().then(setMyAssets).catch(() => setMyAssets([]));
  }

  useEffect(() => {
    loadMine();
  }, [canManageAssets]);

  function updateForm(field, value) {
    setForm((current) => ({ ...current, [field]: value }));
  }

  function beginEdit(asset) {
    setEditingAssetId(asset.id);
    setForm({
      name: asset.name,
      description: asset.description,
      category: asset.category,
      dailyRate: String(asset.dailyRate),
      securityDeposit: String(asset.securityDeposit),
      location: asset.location,
      conditionNotes: asset.conditionNotes ?? "",
      available: asset.available
    });
    setMessage("");
    setError("");
  }

  function resetForm() {
    setEditingAssetId("");
    setForm(emptyForm);
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setMessage("");
    setError("");
    setSubmitting(true);
    const payload = {
      ...form,
      dailyRate: Number(form.dailyRate),
      securityDeposit: Number(form.securityDeposit)
    };

    try {
      if (editingAssetId) {
        await updateAsset(editingAssetId, payload);
        setMessage("Asset updated successfully.");
      } else {
        await createAsset(payload);
        setMessage("Asset created successfully.");
      }
      resetForm();
      loadMine();
      onAssetsChanged?.();
    } catch (requestError) {
      setError(requestError?.response?.data?.message ?? "Asset save failed. Check the form and try again.");
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <section>
      <div className="section-heading">
        <div>
          <p className="eyebrow">Marketplace</p>
          <h2>Available Assets</h2>
          {canManageAssets ? <p className="section-copy">Use the `My Assets` cards below to pick an item to edit.</p> : null}
          {!canManageAssets ? <p className="section-copy">Search by asset name, category, or city to find rentals faster.</p> : null}
        </div>
      </div>

      <div className="panel search-panel">
        <div className="search-grid">
          <label className="search-field">
            Search assets
            <input
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              placeholder="Camera, drill, Bangalore..."
            />
          </label>
          <label className="search-field">
            Category
            <select value={categoryFilter} onChange={(e) => setCategoryFilter(e.target.value)}>
              {assetCategories.map((category) => (
                <option key={category} value={category}>
                  {category === "ALL" ? "All categories" : category}
                </option>
              ))}
            </select>
          </label>
          <label className="search-field">
            Location
            <select value={locationFilter} onChange={(e) => setLocationFilter(e.target.value)}>
              {assetLocations.map((location) => (
                <option key={location} value={location}>
                  {location === "ALL" ? "All locations" : location}
                </option>
              ))}
            </select>
          </label>
        </div>
        <p className="results-copy">
          Showing {filteredAssets.length} of {assets.length} assets
        </p>
      </div>

      {canManageAssets ? (
        <div className="panel booking-form-panel">
          <h3>{editingAssetId ? "Edit Asset" : "Add Asset"}</h3>
          <form className="asset-form" onSubmit={handleSubmit}>
            <label>
              Name
              <input value={form.name} onChange={(e) => updateForm("name", e.target.value)} required />
            </label>
            <label>
              Category
              <select value={form.category} onChange={(e) => updateForm("category", e.target.value)}>
                <option value="TOOL">Tool</option>
                <option value="CAMERA">Camera</option>
                <option value="EQUIPMENT">Equipment</option>
                <option value="ELECTRONICS">Electronics</option>
                <option value="OTHER">Other</option>
              </select>
            </label>
            <label className="asset-form-wide">
              Description
              <input value={form.description} onChange={(e) => updateForm("description", e.target.value)} required />
            </label>
            <label>
              Daily rate
              <input type="number" step="0.01" value={form.dailyRate} onChange={(e) => updateForm("dailyRate", e.target.value)} required />
            </label>
            <label>
              Security deposit
              <input type="number" step="0.01" value={form.securityDeposit} onChange={(e) => updateForm("securityDeposit", e.target.value)} required />
            </label>
            <label>
              Location
              <input value={form.location} onChange={(e) => updateForm("location", e.target.value)} required />
            </label>
            <label className="asset-form-wide">
              Condition notes
              <input value={form.conditionNotes} onChange={(e) => updateForm("conditionNotes", e.target.value)} />
            </label>
            <label className="checkbox-row">
              <input
                type="checkbox"
                checked={form.available}
                onChange={(e) => updateForm("available", e.target.checked)}
              />
              Available for booking
            </label>
            <div className="asset-actions">
              <button className="primary-button" type="submit" disabled={submitting}>
                {submitting ? "Saving..." : editingAssetId ? "Update Asset" : "Add Asset"}
              </button>
              {editingAssetId ? (
                <button type="button" className="secondary-button" onClick={resetForm}>
                  Cancel Edit
                </button>
              ) : null}
            </div>
          </form>
          {message ? <p className="success-text">{message}</p> : null}
          {error ? <p className="error-text">{error}</p> : null}
        </div>
      ) : null}

      <div className="asset-grid">
        {filteredAssets.map((asset) => (
          <article key={asset.id} className="asset-card">
            <div className="asset-card-top">
              <span className="tag">{asset.category}</span>
              <span className="tag subdued">{asset.location}</span>
            </div>
            <h3>{asset.name}</h3>
            <p>{asset.description}</p>
            <div className="price-row">
              <strong>{formatInr(asset.dailyRate)}/day</strong>
              <span>Deposit {formatInr(asset.securityDeposit)}</span>
            </div>
            <small>Owner: {asset.ownerName}</small>
          </article>
        ))}
        {filteredAssets.length === 0 ? <p className="panel empty-state">No assets match your search yet.</p> : null}
      </div>

      {canManageAssets ? (
        <div className="panel">
          <h3>My Assets</h3>
          <div className="review-list">
            {myAssets.length === 0 ? <p>You have not listed any assets yet.</p> : null}
            {myAssets.map((asset) => (
              <article key={asset.id} className="booking-item">
                <div className="review-head">
                  <strong>{asset.name}</strong>
                  <span>{asset.available ? "AVAILABLE" : "UNAVAILABLE"}</span>
                </div>
                <p>{asset.description}</p>
                <small>
                  {asset.category} | {formatInr(asset.dailyRate)}/day | Deposit {formatInr(asset.securityDeposit)}
                </small>
                <div className="inline-actions">
                  <button type="button" className="secondary-button" onClick={() => beginEdit(asset)}>
                    Edit
                  </button>
                </div>
              </article>
            ))}
          </div>
        </div>
      ) : null}
    </section>
  );
}
