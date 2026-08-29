const $ = (s) => document.querySelector(s);

const content = $("#content");

let me = null;

let currentPage = "dashboard";

let lastReport = null;

let toastTimer = null;

let hostelsCache = [];


/* =========================================================
   API
   ========================================================= */

async function api(url, options = {}) {

  const response = await fetch(
    "/api" + url,
    {
      credentials: "same-origin",
      ...options,

      headers: {
        ...(options.body
          ? { "Content-Type": "application/json" }
          : {}),

        ...(options.headers || {})
      }
    }
  );


  let data = {};

  try {
    data = await response.json();
  }
  catch (_) {}


  if (!response.ok) {

    throw new Error(
      data.error ||
      data.message ||
      `Request failed (${response.status})`
    );

  }


  return data;
}


/* =========================================================
   HELPERS
   ========================================================= */

function esc(v) {

  return String(v ?? "").replace(
    /[&<>'"]/g,

    c => ({
      "&": "&amp;",
      "<": "&lt;",
      ">": "&gt;",
      "'": "&#39;",
      '"': "&quot;"
    }[c])
  );

}


function fmt(v, digits = 1) {

  const n = Number(v);

  return Number.isFinite(n)
    ? n.toFixed(digits)
    : "0.0";

}


function safeClass(v) {

  return String(v ?? "")
    .replace(/[^A-Za-z0-9_-]/g, "");

}


function pill(v) {

  const value = String(v ?? "");

  return `
    <span class="pill ${safeClass(value)}">
      ${esc(value)}
    </span>
  `;

}


function emptyRow(
  cols,
  text = "No records found."
) {

  return `
    <tr>
      <td
        colspan="${cols}"
        class="empty-row"
      >
        ${esc(text)}
      </td>
    </tr>
  `;

}


function toast(message) {

  const t = $("#toast");

  if (!t) return;

  t.textContent = message;

  t.classList.add("show");

  clearTimeout(toastTimer);

  toastTimer = setTimeout(
    () => t.classList.remove("show"),
    2600
  );

}


function message(
  el,
  text,
  kind = "success"
) {

  if (!el) return;

  el.textContent = text || "";

  el.className =
    `message ${kind}`;

}


/* =========================================================
   ROLE
   ========================================================= */

function roleDescription(role) {

  if (role === "ADMIN") {

    return (
      "You have full administrative access. " +
      "Manage users, hostels, utility readings, alerts and reports."
    );

  }


  if (role === "STAFF") {

    return (
      "You have operational access. " +
      "Enter utility readings, monitor consumption, manage alerts and generate reports."
    );

  }


  return (
    "You have read-only access. " +
    "View utility usage, monitoring charts, alerts, anomalies and hostel rankings."
  );

}


/* =========================================================
   NAVIGATION
   ========================================================= */

const navMain = [

  ["dashboard", "Dashboard"],

  ["utilities", "Utility Monitoring"],

  ["water", "Water Monitoring"],

  ["alerts", "Alerts"],

  ["ranking", "Hostel Ranking"],

  ["reports", "Reports"]

];


function buildNav() {

  let html = navMain
    .map(
      ([id, label]) => `
        <button
          class="nav-btn"
          data-page="${id}"
        >
          ${label}
        </button>
      `
    )
    .join("");


  if (me.role === "ADMIN") {

    html += `

      <div class="nav-section">
        ADMINISTRATION
      </div>

      <button
        class="nav-btn"
        data-page="users"
      >
        User Management
      </button>

      <button
        class="nav-btn"
        data-page="hostels"
      >
        Hostel Management
      </button>

    `;

  }


  $("#nav").innerHTML = html;


  document
    .querySelectorAll(".nav-btn")
    .forEach(btn => {

      btn.addEventListener(
        "click",
        () => load(btn.dataset.page)
      );

    });

}


function showApp() {

  $("#loginPage")
    .classList
    .add("hidden");


  $("#appPage")
    .classList
    .remove("hidden");


  $("#userLabel").textContent =
    `${me.role} • ${me.username}`;


  buildNav();

}


function showLogin() {

  $("#appPage")
    .classList
    .add("hidden");


  $("#loginPage")
    .classList
    .remove("hidden");


  $("#password").value = "";

}


/* =========================================================
   PAGE TITLES
   ========================================================= */

const titles = {

  dashboard: [
    "Dashboard",
    "Campus utility overview"
  ],

  utilities: [
    "Utility Monitoring",
    "Electricity usage monitoring"
  ],

  water: [
    "Water Monitoring",
    "Water usage and anomaly detection"
  ],

  alerts: [
    "Alerts",
    "Water anomaly and alert history"
  ],

  ranking: [
    "Hostel Ranking",
    "Hostel energy-efficiency ranking"
  ],

  reports: [
    "Reports",
    "Utility and anomaly reports"
  ],

  users: [
    "User Management",
    "User account management"
  ],

  hostels: [
    "Hostel Management",
    "Hostel management"
  ]

};


function setHeader(page) {

  currentPage = page;

  const [
    title,
    subtitle
  ] = titles[page] || [
    page,
    ""
  ];


  $("#pageTitle").textContent =
    title;


  $("#pageSubtitle").textContent =
    subtitle;


  document
    .querySelectorAll(".nav-btn")
    .forEach(btn => {

      btn.classList.toggle(
        "active",
        btn.dataset.page === page
      );

    });

}


/* =========================================================
   SESSION
   ========================================================= */

async function boot() {

  try {

    const session =
      await api("/session");


    if (session?.authenticated) {

      me = session;

      showApp();

      await load("dashboard");

    }

  }
  catch (_) {}

}


/* =========================================================
   PAGE LOADER
   ========================================================= */

async function load(page) {

  if (!me) return;


  setHeader(page);


  content.innerHTML = `
    <div class="loading">
      Loading...
    </div>
  `;


  try {

    if (page === "dashboard") {

      await dashboard();

    }

    else if (page === "utilities") {

      await utilities();

    }

    else if (page === "water") {

      await water();

    }

    else if (page === "alerts") {

      await alerts();

    }

    else if (page === "ranking") {

      await rankingPage();

    }

    else if (page === "reports") {

      await reportsPage();

    }

    else if (page === "users") {

      await usersPage();

    }

    else if (page === "hostels") {

      await hostelsPage();

    }

  }
  catch (e) {

    content.innerHTML = `

      <div class="card">

        <h3 class="card-title">
          Unable to load this page
        </h3>

        <p>
          ${esc(e.message)}
        </p>

      </div>

    `;

  }

}


/* =========================================================
   SVG LINE CHART
   ========================================================= */

function lineChart(
  series,
  height = 300
) {

  const width = 900;

  const padL = 52;

  const padR = 20;

  const padT = 22;

  const padB = 42;


  const all =
    series.flatMap(
      s => s.values
    );


  const max =
    Math.max(
      1,
      ...all.map(Number)
    );


  const count =
    Math.max(
      1,
      ...series.map(
        s => s.values.length
      )
    );


  const x = i =>
    padL +
    (
      i *
      (width - padL - padR)
    ) /
    Math.max(
      1,
      count - 1
    );


  const y = v =>
    padT +
    (
      height -
      padT -
      padB
    ) *
    (
      1 -
      Number(v) / max
    );


  let svg = `

    <svg
      viewBox="0 0 ${width} ${height}"
      role="img"
      aria-label="Utility consumption chart"
    >

  `;


  for (
    let i = 0;
    i <= 4;
    i++
  ) {

    const yy =
      padT +
      i *
      (
        height -
        padT -
        padB
      ) /
      4;


    const val =
      max *
      (
        1 -
        i / 4
      );


    svg += `

      <line
        x1="${padL}"
        y1="${yy}"
        x2="${width - padR}"
        y2="${yy}"
        stroke="#e5e7eb"
      />

      <text
        x="${padL - 8}"
        y="${yy + 4}"
        text-anchor="end"
        font-size="10"
        fill="#6b7280"
      >
        ${fmt(val, 0)}
      </text>

    `;

  }


  series.forEach(
    (s, si) => {

      if (!s.values.length)
        return;


      const points =
        s.values
          .map(
            (v, i) =>
              `${x(i)},${y(v)}`
          )
          .join(" ");


      const stroke =
        si === 0
          ? "#f59e0b"
          : "#0ea5e9";


      svg += `

        <polyline
          fill="none"
          stroke="${stroke}"
          stroke-width="3"
          points="${points}"
        />

      `;


      s.values.forEach(
        (v, i) => {

          svg += `

            <circle
              cx="${x(i)}"
              cy="${y(v)}"
              r="3.5"
              fill="${stroke}"
            />

          `;


          if (s.labels?.[i]) {

            svg += `

              <text
                x="${x(i)}"
                y="${height - 16}"
                text-anchor="middle"
                font-size="9"
                fill="#6b7280"
              >
                ${esc(s.labels[i])}
              </text>

            `;

          }

        }
      );

    }
  );


  svg += `

      <line
        x1="${padL}"
        y1="${height - padB}"
        x2="${width - padR}"
        y2="${height - padB}"
        stroke="#94a3b8"
      />

    </svg>

  `;


  return svg;

}


/* =========================================================
   DASHBOARD
   ========================================================= */

async function dashboard() {

  const data =
    await api("/dashboard");


  const s =
    data.stats || {};


  const readings =
    await api(
      "/readings?type=ELECTRICITY"
    );


  const waters =
    await api(
      "/readings?type=WATER"
    );


  const grouped = {};


  [
    ...readings,
    ...waters
  ].forEach(r => {

    const d =
      String(r.date);


    grouped[d] ||=
      {
        e: 0,
        w: 0
      };


    if (
      String(r.type) ===
      "ELECTRICITY"
    ) {

      grouped[d].e +=
        Number(r.consumption) || 0;

    }


    if (
      String(r.type) ===
      "WATER"
    ) {

      grouped[d].w +=
        Number(r.consumption) || 0;

    }

  });


  const dates =
    Object.keys(grouped)
      .sort();


  const chartDates =
    dates.slice(-10);


  const eVals =
    chartDates.map(
      d => grouped[d].e
    );


  const wVals =
    chartDates.map(
      d => grouped[d].w
    );


  let html = `

    <div class="stack">

      <div class="welcome">

        <h2>
          Welcome, ${esc(me.username)}!
        </h2>

        <p>
          ${esc(
            roleDescription(me.role)
          )}
        </p>

      </div>


      <div class="stats-row">

        ${stat(
          "Total Electricity",
          s.electricity,
          "amber"
        )}

        ${stat(
          "Total Water",
          s.water,
          "blue"
        )}

        ${stat(
          "Active Alerts",
          s.alerts,
          "red"
        )}

        ${stat(
          "Water Anomalies",
          s.anomalies,
          "orange"
        )}

      </div>


      <div class="stats-row three">

        ${stat(
          "Total Hostels",
          s.hostels,
          "navy"
        )}

        ${stat(
          "Avg Efficiency",
          s.efficiency,
          "green"
        )}

        ${stat(
          "Best Hostel",
          s.bestHostel,
          "purple"
        )}

      </div>


      <div class="card">

        <div class="card-title">
          Utility Consumption Overview
        </div>

        <div class="chart">

          ${lineChart([
            {
              name: "Electricity",
              values: eVals,
              labels: chartDates
            },
            {
              name: "Water",
              values: wVals,
              labels: chartDates
            }
          ])}

        </div>


        <div class="chart-legend">

          <span style="color:#f59e0b">
            <i class="legend-dot"></i>
            Electricity (kWh)
          </span>

          <span style="color:#0ea5e9">
            <i class="legend-dot"></i>
            Water (L)
          </span>

        </div>

      </div>

  `;


  if (me.role === "ADMIN") {

    const ec =
      readings.reduce(
        (a, r) =>
          a +
          (
            Number(r.consumption) ||
            0
          ),
        0
      ) * 8;


    const wc =
      waters.reduce(
        (a, r) =>
          a +
          (
            Number(r.consumption) ||
            0
          ),
        0
      ) * 0.05;


    html += `

      <div class="card">

        <div class="card-title">
          Utility Cost Overview (Admin)
        </div>

        <div class="cost-cards">

          ${stat(
            "Electricity Cost",
            "₹" + fmt(ec, 2),
            "amber"
          )}

          ${stat(
            "Water Cost",
            "₹" + fmt(wc, 2),
            "blue"
          )}

          ${stat(
            "Total Cost",
            "₹" + fmt(
              ec + wc,
              2
            ),
            "red"
          )}

        </div>

      </div>

    `;

  }


  html += `
    </div>
  `;


  content.innerHTML = html;

}


function stat(
  label,
  value,
  cls
) {

  return `

    <div class="stat-card ${cls}">

      <div class="label">
        ${esc(label)}
      </div>

      <div class="value">
        ${esc(value ?? "0")}
      </div>

    </div>

  `;

}


/* =========================================================
   HOSTELS
   ========================================================= */

async function getHostels() {

  if (!hostelsCache.length) {

    hostelsCache =
      await api("/hostels");

  }


  return hostelsCache;

}


function hostelOptions(
  hostels,
  selected = ""
) {

  return `

    <option value="">
      Select hostel
    </option>

    ${
      hostels
        .map(
          h => `

            <option
              value="${h.id}"
              ${
                String(h.id) ===
                String(selected)
                  ? "selected"
                  : ""
              }
            >
              ${esc(h.name)}
            </option>

          `
        )
        .join("")
    }

  `;

}


/* =========================================================
   ELECTRICITY
   ========================================================= */

async function utilities() {

  const hostels =
    await getHostels();


  const canEdit =
    me.role !== "STUDENT";


  const readings =
    await api(
      "/readings?type=ELECTRICITY"
    );


  content.innerHTML = `

    <div class="stack">

      <div>

        <div class="page-title">
          Electricity Usage Monitoring
        </div>

        <div class="page-subtitle">
          Track and manage electricity consumption across all hostels
        </div>

      </div>


      ${
        canEdit
          ? `

            <div class="card">

              <div class="card-title">
                Add New Electricity Reading
              </div>

              <form
                id="readingForm"
                class="form-grid"
              >

                <div class="form-field">

                  <label>
                    Hostel
                  </label>

                  <select
                    id="rHostel"
                    class="form-control"
                    required
                  >
                    ${hostelOptions(hostels)}
                  </select>

                </div>


                <div class="form-field">

                  <label>
                    Date
                  </label>

                  <input
                    id="rDate"
                    class="form-control"
                    type="date"
                    value="${
                      new Date()
                        .toISOString()
                        .slice(0, 10)
                    }"
                    required
                  >

                </div>


                <div class="form-field">

                  <label>
                    Previous Reading
                  </label>

                  <input
                    id="rPrev"
                    class="form-control"
                    type="number"
                    step="0.01"
                    required
                  >

                </div>


                <div class="form-field">

                  <label>
                    Current Reading
                  </label>

                  <input
                    id="rCurr"
                    class="form-control"
                    type="number"
                    step="0.01"
                    required
                  >

                </div>


                <div class="row">

                  <button
                    class="action-button btn-blue"
                    type="submit"
                  >
                    Add Reading
                  </button>

                </div>

              </form>


              <div
                id="utilityMessage"
                class="message"
              ></div>

            </div>

          `
          : ""
      }


      <div class="card">

        <div class="card-title">
          Electricity Readings
        </div>


        <div
          class="row"
          style="margin-bottom:12px"
        >

          <select
            id="uFilterHostel"
            class="form-control"
            style="width:180px"
          >

            <option value="">
              All Hostels
            </option>

            ${
              hostels
                .map(
                  h => `
                    <option value="${h.id}">
                      ${esc(h.name)}
                    </option>
                  `
                )
                .join("")
            }

          </select>


          <select
            id="uFilterStatus"
            class="form-control"
            style="width:150px"
          >

            <option value="">
              All Status
            </option>

            <option>
              NORMAL
            </option>

            <option>
              WARNING
            </option>

            <option>
              CRITICAL
            </option>

          </select>


          <button
            id="applyUtilityFilters"
            class="action-button btn-blue"
          >
            Apply Filters
          </button>


          <button
            id="clearUtilityFilters"
            class="action-button btn-light"
          >
            Clear
          </button>


          ${
            canEdit
              ? `

                <button
                  id="deleteReading"
                  class="action-button btn-red"
                >
                  Delete Selected
                </button>

              `
              : ""
          }

        </div>


        <div
          id="utilityTable"
          class="table-wrap"
        ></div>

      </div>

    </div>

  `;


  renderUtilityTable(
    readings,
    canEdit
  );


  if (canEdit) {

    $("#readingForm")
      .addEventListener(
        "submit",
        async e => {

          e.preventDefault();


          try {

            await api(
              "/readings",
              {
                method: "POST",

                body: JSON.stringify({

                  hostelId:
                    Number(
                      $("#rHostel").value
                    ),

                  type:
                    "ELECTRICITY",

                  date:
                    $("#rDate").value,

                  previousReading:
                    Number(
                      $("#rPrev").value
                    ),

                  currentReading:
                    Number(
                      $("#rCurr").value
                    )

                })

              }
            );


            message(
              $("#utilityMessage"),
              "Reading added successfully."
            );


            e.target.reset();


            $("#rDate").value =
              new Date()
                .toISOString()
                .slice(0, 10);


            renderUtilityTable(
              await api(
                "/readings?type=ELECTRICITY"
              ),
              canEdit
            );

          }
          catch (err) {

            message(
              $("#utilityMessage"),
              err.message,
              "error"
            );

          }

        }
      );


    $("#deleteReading")
      .addEventListener(
        "click",
        async () => {

          const id =
            document.querySelector(
              "input[name=utilitySelect]:checked"
            )?.value;


          if (!id) {

            toast(
              "Please select a reading to delete."
            );

            return;

          }


          try {

            await api(
              "/readings/" + id,
              {
                method: "DELETE"
              }
            );


            toast(
              "Reading deleted."
            );


            renderUtilityTable(
              await api(
                "/readings?type=ELECTRICITY"
              ),
              canEdit
            );

          }
          catch (err) {

            toast(err.message);

          }

        }
      );

  }


  $("#applyUtilityFilters")
    .addEventListener(
      "click",
      async () => {

        const hid =
          $("#uFilterHostel").value;


        const st =
          $("#uFilterStatus").value;


        let url =
          "/readings?type=ELECTRICITY";


        if (hid) {

          url +=
            "&hostelId=" +
            encodeURIComponent(hid);

        }


        if (st) {

          url +=
            "&status=" +
            encodeURIComponent(st);

        }


        renderUtilityTable(
          await api(url),
          canEdit
        );

      }
    );


  $("#clearUtilityFilters")
    .addEventListener(
      "click",
      () =>
        renderUtilityTable(
          readings,
          canEdit
        )
    );

}


function renderUtilityTable(
  rows,
  canEdit
) {

  $("#utilityTable").innerHTML = `

    <table>

      <thead>

        <tr>

          ${
            canEdit
              ? "<th></th>"
              : ""
          }

          <th>Hostel</th>

          <th>Date</th>

          <th>Previous</th>

          <th>Current</th>

          <th>Consumption</th>

          <th>Unit</th>

          <th>Status</th>

        </tr>

      </thead>


      <tbody>

        ${
          rows.length

            ? rows
                .map(
                  r => `

                    <tr>

                      ${
                        canEdit
                          ? `

                            <td>

                              <input
                                type="radio"
                                name="utilitySelect"
                                value="${r.id}"
                              >

                            </td>

                          `
                          : ""
                      }


                      <td>
                        ${esc(r.hostelName)}
                      </td>

                      <td>
                        ${esc(r.date)}
                      </td>

                      <td>
                        ${fmt(
                          r.previousReading,
                          2
                        )}
                      </td>

                      <td>
                        ${fmt(
                          r.currentReading,
                          2
                        )}
                      </td>

                      <td>
                        ${fmt(
                          r.consumption,
                          2
                        )}
                      </td>

                      <td>
                        ${esc(r.unit)}
                      </td>

                      <td>
                        ${pill(r.status)}
                      </td>

                    </tr>

                  `
                )
                .join("")

            : emptyRow(
                canEdit ? 8 : 7
              )

        }

      </tbody>

    </table>

  `;

}


/* =========================================================
   WATER
   ========================================================= */

async function water() {

  const hostels =
    await getHostels();


  const rows =
    await api(
      "/readings?type=WATER"
    );


  const anomalies =
    await api("/anomalies");


  const canDetect =
    me.role !== "STUDENT";


  content.innerHTML = `

    <div class="stack">

      <div>

        <div class="page-title">
          Water Usage Monitoring
        </div>

        <div class="page-subtitle">
          Monitor water consumption, detect leaks and view anomalies
        </div>

      </div>


      <div class="card">

        <div class="card-title">
          Water Consumption Trend
        </div>


        <div class="row">

          <div class="form-field">

            <label>
              Hostel
            </label>

            <select
              id="waterHostel"
              class="form-control"
              style="width:180px"
            >

              <option value="">
                All Hostels
              </option>

              ${
                hostels
                  .map(
                    h => `

                      <option value="${h.id}">
                        ${esc(h.name)}
                      </option>

                    `
                  )
                  .join("")
              }

            </select>

          </div>


          <div class="form-field">

            <label>
              Time Range
            </label>

            <select
              id="waterRange"
              class="form-control"
              style="width:140px"
            >

              <option>
                Daily
              </option>

              <option>
                Weekly
              </option>

              <option>
                Monthly
              </option>

            </select>

          </div>

        </div>


        <div
          id="waterChart"
          class="chart"
          style="margin-top:10px"
        ></div>

      </div>


      <div class="card">

        <div class="card-title">
          Water Readings
        </div>

        <div
          id="waterTable"
          class="table-wrap"
        ></div>

      </div>


      <div class="card">

        <div class="card-title">
          Water Anomaly Detection
        </div>


        <div
          class="row"
          style="margin-bottom:12px"
        >

          ${
            canDetect
              ? `

                <button
                  id="detectAnomalies"
                  class="action-button btn-blue"
                >
                  Run Anomaly Detection
                </button>

              `
              : ""
          }


          <div
            id="detectionMessage"
            class="message"
          ></div>

        </div>


        <div
          id="anomalyTable"
          class="table-wrap"
        ></div>

      </div>

    </div>

  `;


  renderWaterTable(rows);

  renderAnomalyTable(
    anomalies
  );

  updateWaterChart(rows);


  $("#waterHostel")
    .addEventListener(
      "change",
      () => updateWaterChart(rows)
    );


  $("#waterRange")
    .addEventListener(
      "change",
      () => updateWaterChart(rows)
    );


  if (canDetect) {

    $("#detectAnomalies")
      .addEventListener(
        "click",
        async () => {

          try {

            const result =
              await api(
                "/anomalies/detect",
                {
                  method: "POST"
                }
              );


            message(
              $("#detectionMessage"),

              `Detected ${
                result.count ??
                (
                  result.anomalies ||
                  []
                ).length
              } new anomalies.`
            );


            renderAnomalyTable(
              await api(
                "/anomalies"
              )
            );

          }
          catch (err) {

            message(
              $("#detectionMessage"),
              err.message,
              "error"
            );

          }

        }
      );

  }

}


function updateWaterChart(rows) {

  const hid =
    $("#waterHostel").value;


  const range =
    $("#waterRange").value;


  let filtered =
    rows.filter(
      r =>
        !hid ||
        String(r.hostelId) ===
        String(hid)
    );


  if (range === "Weekly") {

    filtered =
      filtered.slice(-7);

  }


  if (range === "Monthly") {

    filtered =
      filtered.slice(-30);

  }


  filtered.sort(
    (a, b) =>
      String(a.date)
        .localeCompare(
          String(b.date)
        )
  );


  const groups = {};


  filtered.forEach(r => {

    groups[r.date] ||= {};

    groups[r.date][r.hostelName] =
      (
        groups[r.date][r.hostelName] ||
        0
      ) +
      Number(r.consumption || 0);

  });


  const names = [
    ...new Set(
      filtered.map(
        r => r.hostelName
      )
    )
  ];


  const dates =
    Object.keys(groups);


  const series =
    names.map(
      n => ({

        name: n,

        values:
          dates.map(
            d =>
              groups[d][n] ||
              0
          ),

        labels: dates

      })
    );


  $("#waterChart").innerHTML =
    dates.length

      ? lineChart(series)

      : `
        <div class="loading">
          No water readings available.
        </div>
      `;

}


function renderWaterTable(rows) {

  $("#waterTable").innerHTML = `

    <table>

      <thead>

        <tr>

          <th>Hostel</th>

          <th>Date</th>

          <th>Previous</th>

          <th>Current</th>

          <th>Consumption</th>

          <th>Unit</th>

          <th>Status</th>

        </tr>

      </thead>


      <tbody>

        ${
          rows.length

            ? rows
                .map(
                  r => `

                    <tr>

                      <td>
                        ${esc(r.hostelName)}
                      </td>

                      <td>
                        ${esc(r.date)}
                      </td>

                      <td>
                        ${fmt(
                          r.previousReading,
                          2
                        )}
                      </td>

                      <td>
                        ${fmt(
                          r.currentReading,
                          2
                        )}
                      </td>

                      <td>
                        ${fmt(
                          r.consumption,
                          2
                        )}
                      </td>

                      <td>
                        ${esc(r.unit)}
                      </td>

                      <td>
                        ${pill(r.status)}
                      </td>

                    </tr>

                  `
                )
                .join("")

            : emptyRow(7)

        }

      </tbody>

    </table>

  `;

}


function renderAnomalyTable(rows) {

  $("#anomalyTable").innerHTML = `

    <table>

      <thead>

        <tr>

          <th>Hostel</th>

          <th>Date</th>

          <th>Actual Usage</th>

          <th>Expected Usage</th>

          <th>Difference</th>

          <th>Severity</th>

          <th>Status</th>

        </tr>

      </thead>


      <tbody>

        ${
          rows.length

            ? rows
                .map(
                  r => `

                    <tr>

                      <td>
                        ${esc(r.hostelName)}
                      </td>

                      <td>
                        ${esc(r.date)}
                      </td>

                      <td>
                        ${fmt(
                          r.actualUsage,
                          2
                        )}
                      </td>

                      <td>
                        ${fmt(
                          r.expectedUsage,
                          2
                        )}
                      </td>

                      <td>
                        ${fmt(
                          r.difference,
                          2
                        )}
                      </td>

                      <td>
                        ${pill(r.severity)}
                      </td>

                      <td>
                        ${esc(r.status)}
                      </td>

                    </tr>

                  `
                )
                .join("")

            : emptyRow(7)

        }

      </tbody>

    </table>

  `;

}


/* =========================================================
   ALERTS
   ========================================================= */

async function alerts() {

  const rows =
    await api("/alerts");


  const canEdit =
    me.role !== "STUDENT";


  content.innerHTML = `

    <div class="stack">

      <div>

        <div class="page-title">
          Alerts Management
        </div>

        <div class="page-subtitle">
          Monitor and manage system alerts
        </div>

      </div>


      <div class="card">

        <div
          class="row"
          style="margin-bottom:12px"
        >

          ${
            canEdit
              ? `

                <button
                  id="ackAlert"
                  class="action-button btn-yellow"
                >
                  Acknowledge
                </button>

                <button
                  id="resolveAlert"
                  class="action-button btn-green"
                >
                  Resolve
                </button>

                <button
                  id="deleteAlert"
                  class="action-button btn-red"
                >
                  Delete
                </button>

              `
              : ""
          }


          <div
            id="alertMessage"
            class="message"
          ></div>

        </div>


        <div
          id="alertTable"
          class="table-wrap"
        ></div>

      </div>

    </div>

  `;


  renderAlerts(
    rows,
    canEdit
  );


  if (canEdit) {

    $("#ackAlert")
      .addEventListener(
        "click",
        () =>
          changeAlert(
            "ACKNOWLEDGED"
          )
      );


    $("#resolveAlert")
      .addEventListener(
        "click",
        () =>
          changeAlert(
            "RESOLVED"
          )
      );


    $("#deleteAlert")
      .addEventListener(
        "click",
        async () => {

          const id =
            document.querySelector(
              "input[name=alertSelect]:checked"
            )?.value;


          if (!id) {

            message(
              $("#alertMessage"),
              "Please select an alert.",
              "error"
            );

            return;

          }


          try {

            await api(
              "/alerts/" + id,
              {
                method: "DELETE"
              }
            );


            message(
              $("#alertMessage"),
              "Alert deleted."
            );


            renderAlerts(
              await api("/alerts"),
              canEdit
            );

          }
          catch (e) {

            message(
              $("#alertMessage"),
              e.message,
              "error"
            );

          }

        }
      );

  }

}


function renderAlerts(
  rows,
  canEdit
) {

  $("#alertTable").innerHTML = `

    <table>

      <thead>

        <tr>

          ${
            canEdit
              ? "<th></th>"
              : ""
          }

          <th>ID</th>

          <th>Hostel</th>

          <th>Type</th>

          <th>Description</th>

          <th>Severity</th>

          <th>Date/Time</th>

          <th>Status</th>

        </tr>

      </thead>


      <tbody>

        ${
          rows.length

            ? rows
                .map(
                  a => `

                    <tr>

                      ${
                        canEdit
                          ? `

                            <td>

                              <input
                                type="radio"
                                name="alertSelect"
                                value="${a.id}"
                              >

                            </td>

                          `
                          : ""
                      }


                      <td>
                        ${a.id}
                      </td>

                      <td>
                        ${esc(a.hostelName)}
                      </td>

                      <td>
                        ${esc(a.type)}
                      </td>

                      <td>
                        ${esc(a.description)}
                      </td>

                      <td>
                        ${pill(a.severity)}
                      </td>

                      <td>
                        ${esc(a.dateTime)}
                      </td>

                      <td>
                        ${pill(a.status)}
                      </td>

                    </tr>

                  `
                )
                .join("")

            : emptyRow(
                canEdit ? 8 : 7
              )

        }

      </tbody>

    </table>

  `;

}


async function changeAlert(
  status
) {

  const id =
    document.querySelector(
      "input[name=alertSelect]:checked"
    )?.value;


  if (!id) {

    message(
      $("#alertMessage"),
      "Please select an alert.",
      "error"
    );

    return;

  }


  try {

    await api(
      "/alerts/" + id + "/status",
      {
        method: "PUT",

        body: JSON.stringify({
          status
        })
      }
    );


    message(
      $("#alertMessage"),
      `Alert marked as ${status}.`
    );


    renderAlerts(
      await api("/alerts"),
      true
    );

  }
  catch (e) {

    message(
      $("#alertMessage"),
      e.message,
      "error"
    );

  }

}


/* =========================================================
   RANKING
   ========================================================= */

async function rankingPage() {

  const data =
    await api("/rankings");


  const rows =
    data.rankings || [];


  const top =
    rows.slice(0, 3);


  content.innerHTML = `

    <div class="stack">

      <div>

        <div class="page-title">
          Hostel Ranking — Energy Efficiency Leaderboard
        </div>

        <div class="page-subtitle">
          Hostels ranked by energy efficiency score
        </div>

      </div>


      <div class="podium">

        ${
          [1, 0, 2]
            .map(i => {

              const r =
                top[i];


              if (!r) {

                return `

                  <div class="podium-card">

                    <div class="podium-name">
                      No data
                    </div>

                  </div>

                `;

              }


              const medals = {

                0: "🥇",

                1: "🥈",

                2: "🥉"

              };


              return `

                <div
                  class="podium-card ${
                    i === 0
                      ? "first"
                      : ""
                  }"
                >

                  <div class="medal">
                    ${medals[i]}
                  </div>

                  <div class="podium-name">
                    ${esc(r.hostelName)}
                  </div>

                  <div class="podium-score">
                    ${fmt(
                      r.efficiencyPercent,
                      1
                    )}%
                  </div>

                </div>

              `;

            })
            .join("")
        }

      </div>


      <div class="card">

        <div class="card-title">
          Full Ranking
        </div>


        <div class="table-wrap">

          <table>

            <thead>

              <tr>

                <th>Rank</th>

                <th>Hostel</th>

                <th>Electricity Usage</th>

                <th>Water Usage</th>

                <th>Efficiency Score</th>

                <th>Efficiency %</th>

              </tr>

            </thead>


            <tbody>

              ${
                rows.length

                  ? rows
                      .map(
                        r => `

                          <tr>

                            <td>
                              #${r.rank}
                            </td>

                            <td>
                              ${esc(r.hostelName)}
                            </td>

                            <td>
                              ${fmt(
                                r.electricityUsage,
                                2
                              )}
                            </td>

                            <td>
                              ${fmt(
                                r.waterUsage,
                                2
                              )}
                            </td>

                            <td>
                              ${fmt(
                                r.efficiencyScore,
                                2
                              )}
                            </td>

                            <td>
                              ${pill(
                                fmt(
                                  r.efficiencyPercent,
                                  1
                                ) + "%"
                              )}
                            </td>

                          </tr>

                        `
                      )
                      .join("")

                  : emptyRow(6)

              }

            </tbody>

          </table>

        </div>

      </div>

    </div>

  `;

}


/* =========================================================
   REPORTS
   ========================================================= */

async function reportsPage() {

  const meta =
    await api("/reports");


  const types =
    meta.types || [];


  const hostels =
    meta.hostels || [];


  content.innerHTML = `

    <div class="stack">

      <div>

        <div class="page-title">
          Report Generation
        </div>

        <div class="page-subtitle">
          Generate and export utility, anomaly, alert and efficiency reports
        </div>

      </div>


      <div class="card">

        <div class="card-title">
          Report Options
        </div>


        <form
          id="reportForm"
          class="form-grid"
        >

          <div class="form-field">

            <label>
              Report Type
            </label>

            <select
              id="reportType"
              class="form-control"
              required
            >

              <option value="">
                Select report
              </option>

              ${
                types
                  .map(
                    t => `

                      <option value="${t}">
                        ${esc(t)}
                      </option>

                    `
                  )
                  .join("")
              }

            </select>

          </div>


          <div class="form-field">

            <label>
              Hostel
            </label>

            <select
              id="reportHostel"
              class="form-control"
            >

              <option value="">
                All Hostels
              </option>

              ${
                hostels
                  .map(
                    h => `

                      <option
                        value="${esc(h.name)}"
                      >
                        ${esc(h.name)}
                      </option>

                    `
                  )
                  .join("")
              }

            </select>

          </div>


          <div class="form-field">

            <label>
              From Date
            </label>

            <input
              id="reportFrom"
              class="form-control"
              type="date"
            >

          </div>


          <div class="form-field">

            <label>
              To Date
            </label>

            <input
              id="reportTo"
              class="form-control"
              type="date"
            >

          </div>


          <div class="row">

            <button
              id="previewReport"
              type="button"
              class="action-button btn-blue"
            >
              Preview
            </button>


            <button
              id="generateReport"
              type="button"
              class="action-button btn-green"
            >
              Generate & Save
            </button>

          </div>

        </form>


        <div
          id="reportMessage"
          class="message"
        ></div>

      </div>


      <div class="card">

        <div class="card-title">
          Report Preview
        </div>

        <div
          id="reportPreview"
          class="preview"
        >
          No report generated yet.
        </div>

      </div>

    </div>

  `;


  $("#previewReport")
    .addEventListener(
      "click",
      () => generateReport(false)
    );


  $("#generateReport")
    .addEventListener(
      "click",
      () => generateReport(true)
    );

}


async function generateReport(
  save
) {

  const type =
    $("#reportType").value;


  if (!type) {

    message(
      $("#reportMessage"),
      "Please select a report type.",
      "error"
    );

    return;

  }


  const payload = {

    type,

    from:
      $("#reportFrom").value ||
      null,

    to:
      $("#reportTo").value ||
      null,

    hostelFilter:
      $("#reportHostel").value ||
      null

  };


  try {

    const report =
      await api(
        save
          ? "/reports/save"
          : "/reports/generate",

        {
          method: "POST",

          body:
            JSON.stringify(payload)
        }
      );


    lastReport =
      report.report ||
      report;


    $("#reportPreview")
      .textContent =
      lastReport.content ||
      "";


    message(
      $("#reportMessage"),

      save
        ? `Report saved to: ${report.path}`
        : "Report preview generated."
    );

  }
  catch (e) {

    message(
      $("#reportMessage"),
      e.message,
      "error"
    );

  }

}


/* =========================================================
   ADMIN USERS
   ========================================================= */

async function usersPage() {

  if (me.role !== "ADMIN") {

    return load("dashboard");

  }


  const rows =
    await api("/accounts");


  content.innerHTML = `

    <div class="stack">

      <div>

        <div class="page-title">
          User Management
        </div>

        <div class="page-subtitle">
          Manage user accounts, roles and access status
        </div>

      </div>


      <div class="card">

        <div class="card-title">
          Add New User
        </div>


        <form
          id="userForm"
          class="form-grid"
        >

          <div class="form-field">

            <label>
              Username
            </label>

            <input
              id="newUsername"
              class="form-control"
              required
            >

          </div>


          <div class="form-field">

            <label>
              Role
            </label>

            <select
              id="newRole"
              class="form-control"
            >

              <option>
                STUDENT
              </option>

              <option>
                STAFF
              </option>

              <option>
                ADMIN
              </option>

            </select>

          </div>


          <div class="row">

            <button
              class="action-button btn-blue"
              type="submit"
            >
              Add User
            </button>

          </div>

        </form>


        <div
          class="row"
          style="margin-top:10px"
        >

          <button
            id="toggleUser"
            class="action-button btn-yellow"
          >
            Enable/Disable
          </button>


          <button
            id="deleteUser"
            class="action-button btn-red"
          >
            Delete User
          </button>


          <div
            id="userMessage"
            class="message"
          ></div>

        </div>

      </div>


      <div class="card">

        <div class="card-title">
          Users
        </div>

        <div
          id="usersTable"
          class="table-wrap"
        ></div>

      </div>

    </div>

  `;


  renderUsers(rows);


  $("#userForm")
    .addEventListener(
      "submit",
      async e => {

        e.preventDefault();


        try {

          await api(
            "/accounts",
            {
              method: "POST",

              body:
                JSON.stringify({

                  username:
                    $(
                      "#newUsername"
                    )
                    .value
                    .trim(),

                  role:
                    $(
                      "#newRole"
                    )
                    .value

                })
            }
          );


          message(
            $("#userMessage"),
            "User added successfully."
          );


          $("#newUsername")
            .value = "";


          renderUsers(
            await api(
              "/accounts"
            )
          );

        }
        catch (err) {

          message(
            $("#userMessage"),
            err.message,
            "error"
          );

        }

      }
    );


  $("#toggleUser")
    .addEventListener(
      "click",
      () => toggleUser()
    );


  $("#deleteUser")
    .addEventListener(
      "click",
      () => deleteUser()
    );

}


function renderUsers(rows) {

  $("#usersTable").innerHTML = `

    <table>

      <thead>

        <tr>

          <th></th>

          <th>Username</th>

          <th>Role</th>

          <th>Status</th>

        </tr>

      </thead>


      <tbody>

        ${
          rows.length

            ? rows
                .map(
                  u => `

                    <tr>

                      <td>

                        <input
                          type="radio"
                          name="userSelect"
                          value="${esc(u.username)}"
                        >

                      </td>

                      <td>
                        ${esc(u.username)}
                      </td>

                      <td>
                        ${esc(u.role)}
                      </td>

                      <td>
                        ${
                          u.enabled
                            ? pill("ENABLED")
                            : pill("CRITICAL")
                        }
                      </td>

                    </tr>

                  `
                )
                .join("")

            : emptyRow(4)

        }

      </tbody>

    </table>

  `;

}


async function toggleUser() {

  const username =
    document.querySelector(
      "input[name=userSelect]:checked"
    )?.value;


  if (!username) {

    message(
      $("#userMessage"),
      "Please select a user.",
      "error"
    );

    return;

  }


  const rows =
    await api("/accounts");


  const u =
    rows.find(
      x =>
        x.username ===
        username
    );


  try {

    await api(
      "/accounts/" +
      encodeURIComponent(username),

      {
        method: "PUT",

        body:
          JSON.stringify({

            username,

            role: u.role,

            enabled:
              !u.enabled

          })

      }
    );


    message(
      $("#userMessage"),

      `${username} is now ${
        u.enabled
          ? "disabled"
          : "enabled"
      }`
    );


    renderUsers(
      await api(
        "/accounts"
      )
    );

  }
  catch (e) {

    message(
      $("#userMessage"),
      e.message,
      "error"
    );

  }

}


async function deleteUser() {

  const username =
    document.querySelector(
      "input[name=userSelect]:checked"
    )?.value;


  if (!username) {

    message(
      $("#userMessage"),
      "Please select a user.",
      "error"
    );

    return;

  }


  try {

    await api(
      "/accounts/" +
      encodeURIComponent(username),

      {
        method: "DELETE"
      }
    );


    message(
      $("#userMessage"),
      "User deleted."
    );


    renderUsers(
      await api(
        "/accounts"
      )
    );

  }
  catch (e) {

    message(
      $("#userMessage"),
      e.message,
      "error"
    );

  }

}


/* =========================================================
   ADMIN HOSTELS
   ========================================================= */

async function hostelsPage() {

  if (me.role !== "ADMIN") {

    return load("dashboard");

  }


  const rows =
    await api("/hostels");


  content.innerHTML = `

    <div class="stack">

      <div>

        <div class="page-title">
          Hostel Management
        </div>

        <div class="page-subtitle">
          Edit hostel details — available beds are calculated automatically
        </div>

      </div>


      <div
        id="hostelGrid"
        class="hostel-grid"
      ></div>

    </div>

  `;


  renderHostels(rows);

}


function renderHostels(rows) {

  $("#hostelGrid").innerHTML =

    rows
      .map(
        h => `

          <div class="hostel-card">

            <div class="hostel-head">

              <div class="hostel-name">
                ${esc(h.name)}
              </div>


              <button
                class="action-button btn-blue"
                data-edit-hostel="${h.id}"
              >
                Edit
              </button>

            </div>


            <div class="hostel-info">

              Floors:
              ${h.floors}

              <br>

              Capacity:
              ${h.capacity}

              <br>

              Current Students:
              ${h.currentStudents}

              <br>

              Vacated Students:
              ${h.vacatedStudents}

              <br>

              <span class="beds">
                Available Beds:
                ${
                  h.capacity -
                  h.currentStudents
                }
              </span>

            </div>

          </div>

        `
      )
      .join("");


  document
    .querySelectorAll(
      "[data-edit-hostel]"
    )
    .forEach(
      b =>
        b.addEventListener(
          "click",
          () =>
            editHostel(
              rows.find(
                h =>
                  String(h.id) ===
                  b.dataset.editHostel
              )
            )
        )
    );

}


function editHostel(h) {

  const name =
    prompt(
      "Hostel name:",
      h.name
    );


  if (name === null)
    return;


  const capacity =
    prompt(
      "Capacity:",
      h.capacity
    );


  if (capacity === null)
    return;


  const current =
    prompt(
      "Current students:",
      h.currentStudents
    );


  if (current === null)
    return;


  const vacated =
    prompt(
      "Vacated students:",
      h.vacatedStudents
    );


  if (vacated === null)
    return;


  if (
    !name.trim() ||
    !Number.isInteger(
      Number(capacity)
    ) ||
    !Number.isInteger(
      Number(current)
    ) ||
    !Number.isInteger(
      Number(vacated)
    )
  ) {

    toast(
      "Enter valid hostel values."
    );

    return;

  }


  api(
    "/hostels/" + h.id,

    {
      method: "PUT",

      body:
        JSON.stringify({

          name:
            name.trim(),

          capacity:
            Number(capacity),

          currentStudents:
            Number(current),

          vacatedStudents:
            Number(vacated)

        })
    }
  )

    .then(
      () => {

        hostelsCache = [];

        toast(
          "Hostel updated."
        );

        hostelsPage();

      }
    )

    .catch(
      e =>
        toast(
          e.message
        )
    );

}


/* =========================================================
   LOGIN
   ========================================================= */

$("#loginForm")
  .addEventListener(
    "submit",
    async e => {

      e.preventDefault();


      const error =
        $("#loginError");


      error.textContent = "";


      const button =
        $("#loginButton");


      button.disabled = true;

      button.textContent =
        "Logging in...";


      try {

        const result =
          await api(
            "/login",
            {
              method: "POST",

              body:
                JSON.stringify({

                  username:
                    $("#username")
                      .value
                      .trim(),

                  password:
                    $("#password")
                      .value,

                  role:
                    $("#role")
                      .value

                })

            }
          );


        me = result;


        showApp();


        await load(
          "dashboard"
        );

      }
      catch (err) {

        error.textContent =
          err.message;

      }
      finally {

        button.disabled = false;

        button.textContent =
          "Login";

      }

    }
  );


/* =========================================================
   FORGOT PASSWORD
   ========================================================= */

$("#forgotPassword")
  .addEventListener(
    "click",
    () =>
      $("#loginError")
        .textContent =
        "Password reset is not available yet."
  );


/* =========================================================
   LOGOUT
   ========================================================= */

$("#logoutButton")
  .addEventListener(
    "click",
    async () => {

      try {

        await api(
          "/logout",
          {
            method: "POST"
          }
        );

      }
      catch (_) {}


      me = null;

      currentPage =
        "dashboard";


      showLogin();


      $("#username")
        .focus();

    }
  );


/* =========================================================
   START APPLICATION
   ========================================================= */

boot();