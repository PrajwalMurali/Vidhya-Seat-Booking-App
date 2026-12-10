(() => {
  "use strict";

  const STORAGE_KEY = "vidhya_frontend_state_v2";
  const HOLD_DURATION_SEC = 20 * 60;

  const DEFAULT_CENTERS = [
    {
      id: "c1",
      name: "Saraswati Silent Reading Room",
      badge: "Top Rated • Near Christ",
      theme: "",
      address: "5th Block, Koramangala (400m from Christ Back Gate)",
      distanceKm: 0.4,
      totalSeats: 80,
      monthlyReserved: 52,
      availableFlex: 14,
      dayPrice: 99,
      weeklyPrice: 549,
      monthlyPrice: 2100,
      updatedMinutesAgo: 3,
      rating: 4.8,
      wifiMbps: 150,
      acHours: "7 AM - 11 PM",
      amenities: ["Wi-Fi", "AC", "Silent Zone", "Power"],
      peakHours: [25, 45, 78, 92, 85, 70, 88, 60],
      reviews: [
        { user: "Ananya R.", rating: 5, text: "Pin-drop silence and zero Wi-Fi drops during mock tests." },
        { user: "Karthik M.", rating: 5, text: "AC stays cool till 11 PM, power socket at every desk." }
      ]
    },
    {
      id: "c2",
      name: "Nalanda 24/7 Study Hub",
      badge: "Featured • 24/7 Access",
      theme: "theme-2",
      address: "SG Palya Main Road, Near Dairy Circle",
      distanceKm: 0.7,
      totalSeats: 110,
      monthlyReserved: 70,
      availableFlex: 6,
      dayPrice: 120,
      weeklyPrice: 699,
      monthlyPrice: 2500,
      updatedMinutesAgo: 8,
      rating: 4.6,
      wifiMbps: 200,
      acHours: "24/7",
      amenities: ["Wi-Fi", "AC", "Power", "24/7"],
      peakHours: [40, 62, 88, 95, 90, 84, 91, 72],
      reviews: [
        { user: "Rohan S.", rating: 5, text: "Lifesaver during exam week. Safe late-night entry with QR." }
      ]
    },
    {
      id: "c3",
      name: "Bodhi Tree Library & Cabins",
      badge: "Quiet Cabins",
      theme: "theme-3",
      address: "BTM 1st Stage, 16th Main Road",
      distanceKm: 1.4,
      totalSeats: 60,
      monthlyReserved: 42,
      availableFlex: 0,
      dayPrice: 95,
      weeklyPrice: 520,
      monthlyPrice: 2000,
      updatedMinutesAgo: 12,
      rating: 4.5,
      wifiMbps: 100,
      acHours: "8 AM - 10 PM",
      amenities: ["Wi-Fi", "AC", "Silent Zone"],
      peakHours: [30, 70, 96, 100, 98, 92, 85, 50],
      reviews: [
        { user: "Meera K.", rating: 4, text: "Very clean washrooms, but fills up fast after 9 AM." }
      ]
    },
    {
      id: "c4",
      name: "Pragati Study Lounge",
      badge: "Budget Friendly",
      theme: "theme-4",
      address: "Tavarekere Main Road, Near Forum Mall",
      distanceKm: 0.9,
      totalSeats: 65,
      monthlyReserved: 35,
      availableFlex: 19,
      dayPrice: 79,
      weeklyPrice: 449,
      monthlyPrice: 1750,
      updatedMinutesAgo: 42,
      rating: 4.3,
      wifiMbps: 80,
      acHours: "9 AM - 9 PM",
      amenities: ["Wi-Fi", "Power"],
      peakHours: [15, 35, 55, 68, 72, 65, 58, 30],
      reviews: [
        { user: "Siddharth V.", rating: 4, text: "Great natural light and plenty of flex desks." }
      ]
    }
  ];

  const DEFAULT_MEMBERS = [
    { id: "m1", centerId: "c1", name: "Aarav Sharma", cabin: "C-04", status: "active" },
    { id: "m2", centerId: "c1", name: "Divya Nair", cabin: "C-11", status: "expiring" },
    { id: "m3", centerId: "c1", name: "Pranav Kulkarni", cabin: "C-19", status: "expired" },
    { id: "m4", centerId: "c2", name: "Neha Verma", cabin: "A-08", status: "active" }
  ];

  function loadState() {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      if (raw) return JSON.parse(raw);
    } catch (_) {}
    return {
      centers: structuredClone(DEFAULT_CENTERS),
      members: structuredClone(DEFAULT_MEMBERS),
      activeHold: null,
      strikes: 0,
      search: "",
      budget: "all",
      filter: "all",
      sort: "seats",
      selectedOwnerCenterId: "c1"
    };
  }

  let state = loadState();

  function saveState() {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
    } catch (_) {}
  }

  const els = {
    roleTabs: document.querySelectorAll(".role-tab"),
    brandHome: document.getElementById("brand-home"),
    views: {
      explore: document.getElementById("view-explore"),
      pass: document.getElementById("view-pass"),
      owner: document.getElementById("view-owner")
    },
    statCenters: document.getElementById("stat-total-centers"),
    statFlex: document.getElementById("stat-total-flex"),
    statVerified: document.getElementById("stat-verified-centers"),
    resultsCount: document.getElementById("results-count"),
    navHoldBadge: document.getElementById("nav-hold-badge"),
    heroSearchForm: document.getElementById("hero-search-form"),
    searchInput: document.getElementById("search-input"),
    budgetSelect: document.getElementById("budget-select"),
    sortSelect: document.getElementById("sort-select"),
    filterChips: document.querySelectorAll("#amenity-filters .chip"),
    centersGrid: document.getElementById("centers-grid"),
    emptyState: document.getElementById("empty-state"),
    resetFiltersBtn: document.getElementById("reset-filters-btn"),
    strikePill: document.getElementById("strike-pill"),
    activeHoldContainer: document.getElementById("active-hold-container"),
    ownerCenterSelect: document.getElementById("owner-center-select"),
    ownerLastUpdated: document.getElementById("owner-last-updated"),
    ownerTotalSeats: document.getElementById("owner-total-seats"),
    ownerMonthlySeats: document.getElementById("owner-monthly-seats"),
    ownerFlexSeats: document.getElementById("owner-flex-seats"),
    ownerOccupancyBar: document.getElementById("owner-occupancy-bar"),
    btnSeatMinus: document.getElementById("btn-seat-minus"),
    btnSeatPlus: document.getElementById("btn-seat-plus"),
    directFlexInput: document.getElementById("direct-flex-input"),
    btnDirectSet: document.getElementById("btn-direct-set"),
    btnMarkVerified: document.getElementById("btn-mark-verified"),
    addMemberForm: document.getElementById("add-member-form"),
    memberName: document.getElementById("member-name"),
    memberCabin: document.getElementById("member-cabin"),
    memberStatus: document.getElementById("member-status"),
    ownerMembersTbody: document.getElementById("owner-members-tbody"),
    centerModal: document.getElementById("center-modal"),
    closeModalBtn: document.getElementById("close-modal-btn"),
    modalBody: document.getElementById("modal-body"),
    toastContainer: document.getElementById("toast-container")
  };

  function showToast(message) {
    const toast = document.createElement("div");
    toast.className = "toast";
    toast.textContent = message;
    els.toastContainer.appendChild(toast);
    setTimeout(() => toast.remove(), 3200);
  }

  function getSeatStatusClass(center) {
    const maxFlex = Math.max(1, center.totalSeats - center.monthlyReserved);
    const ratio = center.availableFlex / maxFlex;
    if (center.availableFlex === 0) return "status-red";
    if (ratio <= 0.25) return "status-amber";
    return "status-green";
  }

  function formatFreshness(mins) {
    if (mins <= 1) return "Verified just now";
    if (mins < 60) return `Verified ${mins}m ago`;
    return `Updated ${Math.floor(mins / 60)}h ago`;
  }

  function renderHeroStats() {
    const totalFlex = state.centers.reduce((sum, c) => sum + c.availableFlex, 0);
    const verifiedCount = state.centers.filter((c) => c.updatedMinutesAgo <= 15).length;

    els.statCenters.textContent = state.centers.length;
    els.statFlex.textContent = totalFlex;
    els.statVerified.textContent = verifiedCount;

    els.navHoldBadge.classList.toggle("hidden", !state.activeHold);
  }

  function getFilteredCenters() {
    const q = state.search.trim().toLowerCase();
    const list = state.centers.filter((c) => {
      const matchesText =
        !q ||
        c.name.toLowerCase().includes(q) ||
        c.address.toLowerCase().includes(q);
      if (!matchesText) return false;

      if (state.budget === "day-low" && c.dayPrice > 100) return false;
      if (state.budget === "monthly-low" && c.monthlyPrice > 2200) return false;

      if (state.filter === "all") return true;
      if (state.filter === "near-christ") return c.distanceKm <= 0.8;
      if (state.filter === "fresh") return c.updatedMinutesAgo <= 15;
      return c.amenities.includes(state.filter);
    });

    list.sort((a, b) => {
      if (state.sort === "seats") return b.availableFlex - a.availableFlex;
      if (state.sort === "distance") return a.distanceKm - b.distanceKm;
      if (state.sort === "freshness") return a.updatedMinutesAgo - b.updatedMinutesAgo;
      if (state.sort === "rating") return b.rating - a.rating;
      return 0;
    });

    return list;
  }

  function renderExplore() {
    const centers = getFilteredCenters();
    els.centersGrid.innerHTML = "";
    els.resultsCount.textContent = `Showing ${centers.length} center${centers.length === 1 ? "" : "s"}`;

    if (centers.length === 0) {
      els.emptyState.classList.remove("hidden");
      return;
    }
    els.emptyState.classList.add("hidden");

    centers.forEach((center) => {
      const maxFlex = center.totalSeats - center.monthlyReserved;
      const statusClass = getSeatStatusClass(center);
      const isStale = center.updatedMinutesAgo > 15;
      const isHeldHere = state.activeHold && state.activeHold.centerId === center.id;

      const card = document.createElement("article");
      card.className = "center-card";
      card.innerHTML = `
        <div class="card-banner ${center.theme}">
          <span class="featured-tag">${center.badge}</span>
          <span class="status-pill ${statusClass}">
            ${center.availableFlex === 0 ? "FULL" : `${center.availableFlex} / ${maxFlex} flex free`}
          </span>
        </div>

        <div class="card-body">
          <div>
            <h3 class="card-title">${center.name}</h3>
            <p class="card-address">${center.address}</p>
          </div>

          <div class="pricing-strip">
            <div class="price-tier">
              <span>Day Pass</span>
              <strong>&#8377;${center.dayPrice}</strong>
            </div>
            <div class="price-tier">
              <span>Weekly</span>
              <strong>&#8377;${center.weeklyPrice}</strong>
            </div>
            <div class="price-tier">
              <span>Monthly Cabin</span>
              <strong>&#8377;${center.monthlyPrice.toLocaleString("en-IN")}</strong>
            </div>
          </div>

          <div class="card-meta-row">
            <span>${center.distanceKm.toFixed(1)} km away &bull; &#9733; ${center.rating.toFixed(1)}</span>
            <span class="freshness-badge ${isStale ? "is-stale" : ""}">
              ${formatFreshness(center.updatedMinutesAgo)}
            </span>
          </div>

          <div class="amenity-tags">
            ${center.amenities.map((a) => `<span class="amenity-tag">${a}</span>`).join("")}
          </div>

          <div class="card-actions">
            <button type="button" class="btn btn-secondary" data-action="details" data-id="${center.id}">
              Amenities &amp; Hours
            </button>
            <button
              type="button"
              class="btn ${isHeldHere ? "btn-teal" : "btn-cta"}"
              data-action="hold"
              data-id="${center.id}"
              ${center.availableFlex === 0 && !isHeldHere ? "disabled" : ""}
            >
              ${isHeldHere ? "View Active Hold" : center.availableFlex === 0 ? "No Flex Seats" : "Hold Seat (20m)"}
            </button>
          </div>
        </div>
      `;
      els.centersGrid.appendChild(card);
    });
  }

  function openCenterModal(centerId) {
    const center = state.centers.find((c) => c.id === centerId);
    if (!center) return;

    const maxFlex = center.totalSeats - center.monthlyReserved;
    const hoursLabels = ["6a", "9a", "12p", "3p", "6p", "8p", "10p", "12a"];
    const barsHtml = center.peakHours
      .map(
        (pct, i) => `
          <div class="peak-bar-col">
            <div class="peak-bar" style="height: ${pct}%" title="${pct}% typical occupancy"></div>
            <span>${hoursLabels[i]}</span>
          </div>
        `
      )
      .join("");

    const reviewsHtml = center.reviews
      .map(
        (r) => `
          <div style="padding:10px 0; border-bottom:1px solid var(--border);">
            <strong>${r.user}</strong> &bull; <span style="color:var(--amber)">&#9733; ${r.rating}.0</span>
            <p style="margin:4px 0 0; font-size:0.86rem; color:var(--text-muted);">${r.text}</p>
          </div>
        `
      )
      .join("");

    els.modalBody.innerHTML = `
      <h2 id="modal-center-name" style="margin:0 0 4px; color:var(--navy);">${center.name}</h2>
      <p style="margin:0 0 14px; font-size:0.88rem; color:var(--text-muted);">${center.address}</p>

      <div class="inventory-breakdown">
        <div class="inv-box"><span>Total Seats</span><strong>${center.totalSeats}</strong></div>
        <div class="inv-box"><span>Monthly Cabins</span><strong>${center.monthlyReserved}</strong></div>
        <div class="inv-box highlight"><span>Available Flex</span><strong>${center.availableFlex} / ${maxFlex}</strong></div>
      </div>

      <p style="font-size:0.86rem; margin:0 0 12px;">
        <strong>Wi-Fi:</strong> ${center.wifiMbps} Mbps &bull; <strong>AC Hours:</strong> ${center.acHours} &bull;
        <strong>Day Pass:</strong> &#8377;${center.dayPrice}
      </p>

      <h4 style="margin:12px 0 4px; color:var(--navy);">Typical Peak Hours</h4>
      <div class="peak-chart">${barsHtml}</div>

      <h4 style="margin:14px 0 6px; color:var(--navy);">Verified Visitor Reviews</h4>
      <div>${reviewsHtml}</div>

      <div style="margin-top:18px; display:flex; gap:10px;">
        <button type="button" class="btn btn-cta" id="modal-hold-btn" ${center.availableFlex === 0 ? "disabled" : ""}>
          ${center.availableFlex === 0 ? "Currently Full" : "Hold Flex Seat for 20 Mins"}
        </button>
      </div>
    `;

    document.getElementById("modal-hold-btn").addEventListener("click", () => {
      closeCenterModal();
      createSeatHold(center.id);
    });

    els.centerModal.classList.remove("hidden");
  }

  function closeCenterModal() {
    els.centerModal.classList.add("hidden");
  }

  function createSeatHold(centerId) {
    if (state.strikes >= 3) {
      showToast("Hold paused: 3 missed holds reached. Cooldown active.");
      switchView("pass");
      return;
    }
    if (state.activeHold) {
      showToast("You already have an active hold. Check in or cancel it first.");
      switchView("pass");
      return;
    }

    const center = state.centers.find((c) => c.id === centerId);
    if (!center || center.availableFlex <= 0) {
      showToast("No flex seats available at this center right now.");
      return;
    }

    center.availableFlex -= 1;
    center.updatedMinutesAgo = 0;
    state.activeHold = {
      centerId: center.id,
      centerName: center.name,
      status: "held",
      expiresAt: Date.now() + HOLD_DURATION_SEC * 1000
    };

    saveState();
    renderAll();
    switchView("pass");
    showToast(`Seat held at ${center.name} for 20 minutes!`);
  }

  function renderPassView() {
    els.strikePill.textContent = `${state.strikes} / 3 Strikes`;
    els.strikePill.className = `status-pill ${state.strikes >= 2 ? "status-red" : "status-green"}`;

    if (!state.activeHold) {
      els.activeHoldContainer.innerHTML = `
        <h3 style="margin:0 0 6px; color:var(--navy);">No Active Seat Hold</h3>
        <p style="margin:0 0 14px; font-size:0.88rem; color:var(--text-muted);">
          Browse live study centers in Explore Centers and tap "Hold Seat (20m)" before commuting.
        </p>
        <button type="button" class="btn btn-cta" id="go-explore-btn">Explore Live Seats</button>
      `;
      document.getElementById("go-explore-btn").addEventListener("click", () => switchView("explore"));
      return;
    }

    if (state.activeHold.status === "checked_in") {
      els.activeHoldContainer.innerHTML = `
        <span class="status-pill status-green">CHECKED IN</span>
        <h3 style="margin:10px 0 4px; color:var(--navy);">${state.activeHold.centerName}</h3>
        <p style="margin:0 0 14px; font-size:0.88rem; color:var(--text-muted);">
          QR verified! Your seat is active. Remember to check out when you leave.
        </p>
        <button type="button" class="btn btn-danger" id="btn-checkout-now">Check Out &amp; Free Seat</button>
      `;
      document.getElementById("btn-checkout-now").addEventListener("click", checkoutActiveSession);
      return;
    }

    const remainingMs = Math.max(0, state.activeHold.expiresAt - Date.now());
    const mins = Math.floor(remainingMs / 60000);
    const secs = Math.floor((remainingMs % 60000) / 1000);

    els.activeHoldContainer.innerHTML = `
      <span class="status-pill status-amber">HOLD ACTIVE</span>
      <h3 style="margin:10px 0 2px; color:var(--navy);">${state.activeHold.centerName}</h3>
      <div id="hold-countdown" class="hold-timer">${String(mins).padStart(2, "0")}:${String(secs).padStart(2, "0")}</div>
      <p style="margin:0 0 14px; font-size:0.85rem; color:var(--text-muted);">
        Scan the center's entrance QR before the timer hits 00:00.
      </p>
      <div style="display:flex; gap:10px; flex-wrap:wrap;">
        <button type="button" class="btn btn-teal" id="btn-qr-checkin">Simulate QR Check-In</button>
        <button type="button" class="btn btn-danger" id="btn-cancel-hold">Cancel Hold</button>
      </div>
    `;

    document.getElementById("btn-qr-checkin").addEventListener("click", checkInActiveHold);
    document.getElementById("btn-cancel-hold").addEventListener("click", cancelActiveHold);
  }

  function checkInActiveHold() {
    if (!state.activeHold) return;
    state.activeHold.status = "checked_in";
    saveState();
    renderAll();
    showToast("QR Check-In verified! Enjoy your study session.");
  }

  function cancelActiveHold() {
    if (!state.activeHold) return;
    const center = state.centers.find((c) => c.id === state.activeHold.centerId);
    if (center) {
      const maxFlex = center.totalSeats - center.monthlyReserved;
      center.availableFlex = Math.min(maxFlex, center.availableFlex + 1);
    }
    state.activeHold = null;
    saveState();
    renderAll();
    showToast("Hold cancelled and flex seat released.");
  }

  function checkoutActiveSession() {
    if (!state.activeHold) return;
    const center = state.centers.find((c) => c.id === state.activeHold.centerId);
    if (center) {
      const maxFlex = center.totalSeats - center.monthlyReserved;
      center.availableFlex = Math.min(maxFlex, center.availableFlex + 1);
      center.updatedMinutesAgo = 0;
    }
    state.activeHold = null;
    saveState();
    renderAll();
    showToast("Checked out cleanly! Seat is now live for other students.");
  }

  function tickHoldTimer() {
    if (!state.activeHold || state.activeHold.status !== "held") return;
    const remainingMs = state.activeHold.expiresAt - Date.now();
    if (remainingMs <= 0) {
      const center = state.centers.find((c) => c.id === state.activeHold.centerId);
      if (center) {
        const maxFlex = center.totalSeats - center.monthlyReserved;
        center.availableFlex = Math.min(maxFlex, center.availableFlex + 1);
      }
      state.activeHold = null;
      state.strikes += 1;
      saveState();
      renderAll();
      showToast("Hold expired! Seat released (+1 strike).");
      return;
    }
    const timerEl = document.getElementById("hold-countdown");
    if (timerEl) {
      const mins = Math.floor(remainingMs / 60000);
      const secs = Math.floor((remainingMs % 60000) / 1000);
      timerEl.textContent = `${String(mins).padStart(2, "0")}:${String(secs).padStart(2, "0")}`;
    }
  }

  function renderOwnerView() {
    els.ownerCenterSelect.innerHTML = state.centers
      .map((c) => `<option value="${c.id}" ${c.id === state.selectedOwnerCenterId ? "selected" : ""}>${c.name}</option>`)
      .join("");

    const center = state.centers.find((c) => c.id === state.selectedOwnerCenterId) || state.centers[0];
    if (!center) return;

    const maxFlex = center.totalSeats - center.monthlyReserved;
    const occupiedFlex = maxFlex - center.availableFlex;
    const pct = maxFlex > 0 ? Math.round((occupiedFlex / maxFlex) * 100) : 100;

    els.ownerLastUpdated.textContent = formatFreshness(center.updatedMinutesAgo);
    els.ownerTotalSeats.textContent = center.totalSeats;
    els.ownerMonthlySeats.textContent = center.monthlyReserved;
    els.ownerFlexSeats.textContent = `${center.availableFlex} / ${maxFlex}`;
    els.ownerOccupancyBar.style.width = `${pct}%`;
    els.directFlexInput.max = maxFlex;
    els.directFlexInput.value = center.availableFlex;

    const members = state.members.filter((m) => m.centerId === center.id);
    els.ownerMembersTbody.innerHTML = members.length
      ? members
          .map((m) => {
            const badgeClass =
              m.status === "active" ? "status-green" : m.status === "expiring" ? "status-amber" : "status-red";
            const label = m.status === "active" ? "Active" : m.status === "expiring" ? "Expiring" : "Overdue";
            return `
              <tr>
                <td><strong>${m.name}</strong></td>
                <td>${m.cabin}</td>
                <td><span class="status-pill ${badgeClass}">${label}</span></td>
                <td>
                  <button type="button" class="btn btn-secondary" data-remind="${m.name}" style="padding:5px 10px; font-size:0.78rem;">
                    WhatsApp Alert
                  </button>
                </td>
              </tr>
            `;
          })
          .join("")
      : `<tr><td colspan="4" style="color:var(--text-muted);">No monthly cabins recorded for this center yet.</td></tr>`;
  }

  function adjustOwnerFlex(deltaOrAbsolute, isAbsolute = false) {
    const center = state.centers.find((c) => c.id === state.selectedOwnerCenterId);
    if (!center) return;
    const maxFlex = center.totalSeats - center.monthlyReserved;

    const next = isAbsolute ? deltaOrAbsolute : center.availableFlex + deltaOrAbsolute;
    center.availableFlex = Math.max(0, Math.min(maxFlex, next));
    center.updatedMinutesAgo = 0;

    saveState();
    renderAll();
    showToast(`Updated ${center.name}: ${center.availableFlex} flex seats free.`);
  }

  function switchView(viewName) {
    els.roleTabs.forEach((tab) => {
      tab.classList.toggle("is-active", tab.dataset.view === viewName);
    });
    Object.entries(els.views).forEach(([key, section]) => {
      section.classList.toggle("hidden", key !== viewName);
      section.classList.toggle("is-active", key === viewName);
    });
    window.scrollTo({ top: 0, behavior: "smooth" });
  }

  function renderAll() {
    renderHeroStats();
    renderExplore();
    renderPassView();
    renderOwnerView();
  }

  // Event Listeners
  els.roleTabs.forEach((tab) => {
    tab.addEventListener("click", () => switchView(tab.dataset.view));
  });

  els.brandHome.addEventListener("click", (e) => {
    e.preventDefault();
    switchView("explore");
  });

  els.heroSearchForm.addEventListener("submit", (e) => {
    e.preventDefault();
    state.search = els.searchInput.value;
    state.budget = els.budgetSelect.value;
    state.sort = els.sortSelect.value;
    renderExplore();
    els.centersGrid.scrollIntoView({ behavior: "smooth", block: "start" });
  });

  els.searchInput.addEventListener("input", (e) => {
    state.search = e.target.value;
    renderExplore();
  });

  els.budgetSelect.addEventListener("change", (e) => {
    state.budget = e.target.value;
    renderExplore();
  });

  els.sortSelect.addEventListener("change", (e) => {
    state.sort = e.target.value;
    renderExplore();
  });

  els.filterChips.forEach((chip) => {
    chip.addEventListener("click", () => {
      els.filterChips.forEach((c) => c.classList.remove("is-active"));
      chip.classList.add("is-active");
      state.filter = chip.dataset.filter;
      renderExplore();
    });
  });

  els.resetFiltersBtn.addEventListener("click", () => {
    state.search = "";
    state.budget = "all";
    state.filter = "all";
    els.searchInput.value = "";
    els.budgetSelect.value = "all";
    els.filterChips.forEach((c) => c.classList.toggle("is-active", c.dataset.filter === "all"));
    renderExplore();
  });

  els.centersGrid.addEventListener("click", (e) => {
    const btn = e.target.closest("button[data-action]");
    if (!btn) return;
    const { action, id } = btn.dataset;
    if (action === "details") openCenterModal(id);
    if (action === "hold") {
      if (state.activeHold && state.activeHold.centerId === id) {
        switchView("pass");
      } else {
        createSeatHold(id);
      }
    }
  });

  els.closeModalBtn.addEventListener("click", closeCenterModal);
  els.centerModal.addEventListener("click", (e) => {
    if (e.target === els.centerModal) closeCenterModal();
  });

  els.ownerCenterSelect.addEventListener("change", (e) => {
    state.selectedOwnerCenterId = e.target.value;
    saveState();
    renderOwnerView();
  });

  els.btnSeatMinus.addEventListener("click", () => adjustOwnerFlex(-1));
  els.btnSeatPlus.addEventListener("click", () => adjustOwnerFlex(1));
  els.btnDirectSet.addEventListener("click", () => {
    const val = parseInt(els.directFlexInput.value, 10);
    if (!Number.isNaN(val)) adjustOwnerFlex(val, true);
  });
  els.btnMarkVerified.addEventListener("click", () => adjustOwnerFlex(0));

  els.addMemberForm.addEventListener("submit", (e) => {
    e.preventDefault();
    const name = els.memberName.value.trim();
    const cabin = els.memberCabin.value.trim().toUpperCase();
    const status = els.memberStatus.value;
    if (!name || !cabin) return;

    state.members.unshift({
      id: `m-${Date.now()}`,
      centerId: state.selectedOwnerCenterId,
      name,
      cabin,
      status
    });
    els.memberName.value = "";
    els.memberCabin.value = "";
    saveState();
    renderOwnerView();
    showToast(`Added ${name} (${cabin}) to monthly ledger.`);
  });

  els.ownerMembersTbody.addEventListener("click", (e) => {
    const btn = e.target.closest("button[data-remind]");
    if (!btn) return;
    showToast(`WhatsApp fee reminder queued for ${btn.dataset.remind}.`);
  });

  renderAll();
  setInterval(tickHoldTimer, 1000);
})();
