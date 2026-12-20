const state = {
  products: [],
  suppliers: [],
  lowStockOnly: false
};

const elements = {
  productsTable: document.getElementById("products-table"),
  reorderList: document.getElementById("reorder-list"),
  supplierList: document.getElementById("supplier-list"),
  search: document.getElementById("search-input"),
  lowStockToggle: document.getElementById("low-stock-toggle"),
  productDialog: document.getElementById("product-dialog"),
  productForm: document.getElementById("product-form"),
  supplierSelect: document.querySelector('#product-form [name="supplierId"]'),
  formError: document.getElementById("form-error"),
  saveProduct: document.getElementById("save-product"),
  toast: document.getElementById("toast")
};

async function requestJson(path, options = {}) {
  const response = await fetch(path, {
    ...options,
    headers: {
      ...(options.body ? { "Content-Type": "application/json" } : {}),
      ...options.headers
    }
  });

  if (!response.ok) {
    const body = await response.text();
    let detail = body;
    try {
      const parsed = JSON.parse(body);
      detail = parsed.message || parsed.error || body;
    } catch {
      detail = body;
    }
    throw new Error(detail || `Request failed (${response.status})`);
  }

  if (response.status === 204) return null;
  return response.json();
}

function setConnection(connected, message) {
  const dot = document.getElementById("connection-dot");
  dot.classList.toggle("connected", connected);
  dot.classList.toggle("disconnected", !connected);
  document.getElementById("connection-label").textContent = message;
}

function showToast(message, isError = false) {
  elements.toast.textContent = message;
  elements.toast.classList.toggle("error", isError);
  elements.toast.classList.add("visible");
  window.clearTimeout(showToast.timeout);
  showToast.timeout = window.setTimeout(() => elements.toast.classList.remove("visible"), 3500);
}

function makeElement(tag, className, text) {
  const element = document.createElement(tag);
  if (className) element.className = className;
  if (text !== undefined) element.textContent = text;
  return element;
}

function formatPrice(value) {
  const amount = Number(value);
  return Number.isFinite(amount)
    ? new Intl.NumberFormat(undefined, { style: "currency", currency: "USD" }).format(amount)
    : "—";
}

function isLowStock(product) {
  return product.lowStock ?? Number(product.quantity) <= Number(product.minThreshold);
}

function renderProducts() {
  const searchTerm = elements.search.value.trim().toLowerCase();
  const products = state.products.filter((product) => {
    const matchesSearch = `${product.name ?? ""} ${product.sku ?? ""} ${product.supplier?.name ?? ""}`
      .toLowerCase()
      .includes(searchTerm);
    return matchesSearch && (!state.lowStockOnly || isLowStock(product));
  });

  document.getElementById("visible-count").textContent = String(products.length);
  elements.productsTable.replaceChildren();

  if (products.length === 0) {
    const row = document.createElement("tr");
    const cell = makeElement("td", "table-message", state.products.length
      ? "No products match your search."
      : "No products yet. Add your first product to get started.");
    cell.colSpan = 6;
    row.append(cell);
    elements.productsTable.append(row);
    return;
  }

  for (const product of products) {
    const row = document.createElement("tr");
    const nameCell = document.createElement("td");
    const name = makeElement("span", "product-name");
    name.append(
      makeElement("span", "product-initial", (product.name || "?").trim().charAt(0).toUpperCase()),
      makeElement("span", "", product.name || "Unnamed product")
    );
    nameCell.append(name);

    const sku = makeElement("td", "sku", product.sku || "—");
    const supplier = makeElement("td", "", product.supplier?.name || "—");
    const price = makeElement("td", "price", formatPrice(product.price));
    const quantity = makeElement("td", "quantity", String(product.quantity ?? 0));
    const statusCell = document.createElement("td");
    const lowStock = isLowStock(product);
    const status = makeElement("span", `status-pill${lowStock ? " low" : ""}`);
    status.append(
      makeElement("span", "status-dot"),
      document.createTextNode(lowStock ? "Low stock" : "In stock")
    );
    statusCell.append(status);
    row.append(nameCell, sku, supplier, price, quantity, statusCell);
    elements.productsTable.append(row);
  }
}

function renderReorderList() {
  const lowStockProducts = state.products.filter(isLowStock);
  document.getElementById("reorder-badge").textContent = String(lowStockProducts.length);
  elements.reorderList.replaceChildren();

  if (lowStockProducts.length === 0) {
    elements.reorderList.append(makeElement("p", "subtle-message", "Everything looks healthy. No items need reordering."));
    return;
  }

  for (const product of lowStockProducts.slice(0, 5)) {
    const item = makeElement("div", "reorder-item");
    item.append(
      makeElement("span", "reorder-mark", (product.name || "?").trim().charAt(0).toUpperCase())
    );
    const copy = makeElement("div", "reorder-copy");
    copy.append(
      makeElement("strong", "", product.name || "Unnamed product"),
      makeElement("span", "", `Min. stock ${product.minThreshold ?? 0}`)
    );
    item.append(copy, makeElement("span", "reorder-level", `${product.quantity ?? 0} left`));
    elements.reorderList.append(item);
  }
}

function renderSuppliers() {
  document.getElementById("supplier-count").textContent = String(state.suppliers.length);
  elements.supplierList.replaceChildren();

  if (state.suppliers.length === 0) {
    elements.supplierList.append(makeElement("p", "subtle-message", "No suppliers have been added yet."));
    return;
  }

  for (const supplier of state.suppliers.slice(0, 5)) {
    const item = makeElement("div", "supplier-item");
    item.append(makeElement("span", "supplier-initial", (supplier.name || "?").trim().slice(0, 2).toUpperCase()));
    const copy = makeElement("div", "supplier-copy");
    copy.append(
      makeElement("strong", "", supplier.name || "Unnamed supplier"),
      makeElement("span", "", supplier.email || supplier.phone || "Supplier")
    );
    item.append(copy);
    elements.supplierList.append(item);
  }
}

function renderDashboard() {
  const lowStockCount = state.products.filter(isLowStock).length;
  const unitCount = state.products.reduce((total, product) => total + (Number(product.quantity) || 0), 0);
  document.getElementById("product-count").textContent = String(state.products.length);
  document.getElementById("unit-count").textContent = new Intl.NumberFormat().format(unitCount);
  document.getElementById("low-stock-count").textContent = String(lowStockCount);
  renderProducts();
  renderReorderList();
  renderSuppliers();
  populateSupplierSelect();
}

function populateSupplierSelect() {
  const select = elements.supplierSelect;
  const selectedValue = select.value;
  select.replaceChildren(new Option("Choose a supplier", ""));
  for (const supplier of state.suppliers) {
    select.add(new Option(supplier.name, String(supplier.id)));
  }
  select.value = selectedValue;
}

async function loadDashboard() {
  setConnection(false, "Connecting...");
  try {
    const [products, suppliers] = await Promise.all([
      requestJson("/api/products"),
      requestJson("/api/suppliers")
    ]);
    state.products = products;
    state.suppliers = suppliers;
    renderDashboard();
    setConnection(true, "API connected");
  } catch (error) {
    setConnection(false, "API unavailable");
    elements.productsTable.replaceChildren();
    const row = document.createElement("tr");
    const cell = makeElement("td", "table-message", `Could not load inventory: ${error.message}`);
    cell.colSpan = 6;
    row.append(cell);
    elements.productsTable.append(row);
    elements.reorderList.replaceChildren(makeElement("p", "subtle-message", "Stock alerts are unavailable."));
    elements.supplierList.replaceChildren(makeElement("p", "subtle-message", "Supplier data is unavailable."));
    showToast(`Could not connect to StockFlow: ${error.message}`, true);
  }
}

async function addProduct(event) {
  event.preventDefault();
  elements.formError.textContent = "";
  elements.saveProduct.disabled = true;
  elements.saveProduct.textContent = "Saving...";

  const formData = new FormData(elements.productForm);
  const payload = {
    name: formData.get("name").trim(),
    sku: formData.get("sku").trim(),
    price: Number(formData.get("price")),
    quantity: Number(formData.get("quantity")),
    minThreshold: Number(formData.get("minThreshold")),
    supplierId: Number(formData.get("supplierId"))
  };

  try {
    await requestJson("/api/products", { method: "POST", body: JSON.stringify(payload) });
    elements.productDialog.close();
    elements.productForm.reset();
    await loadDashboard();
    showToast("Product added to your inventory.");
  } catch (error) {
    elements.formError.textContent = error.message || "The product could not be saved.";
  } finally {
    elements.saveProduct.disabled = false;
    elements.saveProduct.textContent = "Save product";
  }
}

document.getElementById("refresh-button").addEventListener("click", loadDashboard);
elements.search.addEventListener("input", renderProducts);
elements.lowStockToggle.addEventListener("click", () => {
  state.lowStockOnly = !state.lowStockOnly;
  elements.lowStockToggle.setAttribute("aria-pressed", String(state.lowStockOnly));
  renderProducts();
});
document.getElementById("open-product-form").addEventListener("click", () => {
  elements.formError.textContent = "";
  if (state.suppliers.length === 0) {
    showToast("Add a supplier before creating a product.", true);
    return;
  }
  elements.productDialog.showModal();
});
document.getElementById("close-product-form").addEventListener("click", () => elements.productDialog.close());
document.getElementById("cancel-product-form").addEventListener("click", () => elements.productDialog.close());
elements.productForm.addEventListener("submit", addProduct);

loadDashboard();
