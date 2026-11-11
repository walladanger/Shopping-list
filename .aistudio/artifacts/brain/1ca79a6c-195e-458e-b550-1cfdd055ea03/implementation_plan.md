# SmartList: Listonic-Style Grocery & Price Comparison App

An offline-first, family-synced grocery management application inspired by the Listonic dark aesthetic. Designed for budget-conscious shoppers to organize items by category, compare unit prices ($/oz and $/lb) across local retailers (Walmart, Publix, Winn-Dixie, Aldi), track active weekly BOGO circulars, scan pantry barcodes, and stay within trip budgets.

---

## User Review & Critical Decisions

> [!IMPORTANT]
> The following confirmed decisions guide the implementation based on your responses:

- **Confirmed Aesthetic**: Listonic dark theme (`#121316` deep charcoal background, `#1E1F24` surface cards, category icon badges with vibrant grocery accent tags, blue/green check rings, and clear unit pills).
- **Confirmed Family Sync**: 6-character alphanumeric sync code (e.g. `FAM-892`) for instant cross-device pairing with full offline-first local caching and automatic delta sync.
- **Confirmed Store Deals & Circulars**: Preloaded active weekly circulars and BOGO sales for Publix, Aldi, Walmart, and Winn-Dixie, with an interactive circular editor to add/edit custom local flyer promotions.
- **Unit Pricing Standard**: All price comparisons strictly normalize to **Price Per Ounce ($/oz)** alongside standard $/lb and package totals so you always find the true cheapest price (e.g. chicken breast across Publix vs. Aldi vs. Walmart).

---

## 1. Overview & Core Concept

- **What It Does**: SmartList helps households manage grocery lists with zero friction. It categorizes items into visual grocery aisles (Dairy & Eggs, Produce, Meat & Seafood, Pantry, etc.), provides a barcode scanner for quick pantry restocking, auto-matches favorited items against active Publix and Aldi BOGO sales, calculates price-per-ounce across competing local stores, tracks real-time spending against a store budget, and exports formatted CSV lists.
- **Target Audience / Persona**: Smart household shoppers, couponers, and meal planners who prioritize per-unit value, seek BOGO sales at Publix, buy staples at Aldi/Walmart, and need synchronized lists across family members' phones.
- **Key Value**: True price clarity ($/oz comparison) and automated deal discovery (BOGO alerts and circular matching) without unnecessary AI recipe chatbots or bloat.

---

## 2. User Experience & Visual Design

### Key User Flows

1. **Managing & Checking Items (Listonic View)**:
   - Floating header displays active store selector (e.g., *All Stores*, *Publix*, *Aldi*, *Walmart*, *Winn-Dixie*), share sync code badge, and budget pill.
   - Items grouped by category with emoji/drawable icons (Fruits & Veggies, Dairy & Eggs, Meat & Poultry, Bakery, Beverages, Snacks, Frozen, Household).
   - Each item row shows the item name, unit & quantity badge (e.g. `2 lbs`, `1 gallon`, `16 oz`), price-per-oz indicator, store tag, and a smooth check-off ring that strikes through checked items with an animated counter.
   - Bottom Action Bar features a prominent `+ Add Item` button with quick-add category chips and unit selectors (`oz`, `lb`, `pcs`, `gal`, `cans`, `loaf`).

2. **Store Price & Per-Ounce Comparison**:
   - Tapping an item or navigating to the **Compare** tab displays a side-by-side comparison across Walmart, Publix, Aldi, and Winn-Dixie.
   - Every store entry shows package price, weight, calculated **Price per Ounce ($/oz)**, and calculated **Price per Pound ($/lb)**.
   - Highlights the "Best Value" store with a green badge and indicates if a BOGO sale is currently active (e.g., *Publix BOGO: $4.99 for two 16 oz packs = $0.16/oz*).

3. **Active Weekly Circulars & BOGO Sales**:
   - Tab dedicated to current sales flyers for Publix, Aldi, Winn-Dixie, and Walmart.
   - Filters for BOGO (Buy One Get One Free), Half-Off, and Weekly Specials.
   - Visual flyer cards with expiration countdowns and a 1-tap "Add to List" or "Add to Favorites" button.
   - Notification banner alerting when a favorited staple (e.g. Kerrygold butter, Boneless chicken breasts) enters a new BOGO cycle.

4. **Barcode Pantry Scanner**:
   - Tap the Barcode icon in the Add bar to launch CameraX ML Kit barcode scanner (with manual UPC input fallback).
   - Instantly resolves pantry items, fills name, default weight/unit, and adds directly to the active shopping list.

5. **Store Visit Budget Tracker**:
   - When entering a store, tap "Start Trip" to activate the in-store budget HUD.
   - Enter your target budget (e.g. `$75.00`). As you check off items in the cart, the running total updates in real time with a progress bar and alert if projected cart exceeds your limit.

6. **Export & Family Sync**:
   - **CSV Export**: 1-tap export generating a clean CSV file with Item Name, Category, Quantity, Unit, Store, Unit Price ($/oz), and Checked Status for printing, spreadsheets, or messaging.
   - **6-Character Sync**: Generate or join a 6-character room code to seamlessly synchronize changes between family devices.

### Visual Identity & Theme

- **Aesthetic Direction**: High-contrast, clean Listonic dark aesthetic (`Dark Onyx` background with rounded elevated slate cards).
- **Color Palette**:
  - Background: Deep Charcoal (`#121316`)
  - Surface Cards: Slate Dark (`#1C1E24`)
  - Card Border / Dividers: Subtle Stroke (`#2A2D35`)
  - Primary Accent / Action: Electric Sky Blue (`#3B82F6`) and Listonic Mint Green (`#10B981`)
  - BOGO & Deal Badge: Radiant Amber Gold (`#F59E0B`)
  - Checked State: Muted Graphite (`#6B7280`) with clean strike-through
  - Per-Oz Tag: Soft Cyan (`#06B6D4`)
- **Typography**:
  - Header: Bold sans-serif display, clear hierarchy (`HeadlineMedium` 20sp, `TitleMedium` 16sp)
  - Quantities & Units: Medium weight pill badges (`LabelMedium` 12sp)
  - Per-Oz Comparison: Monospace or high-legibility tabular figures (`BodySmall` 13sp bold)
- **Component Styling & Layout**:
  - Floating Quick-Add input bar at the bottom with expandable unit & category pills.
  - Tappable circular checkboxes with spring animation.
  - Category headers with colored category badges.

---

## 3. Key Product Decisions & Trade-Offs

- **Decision 1: Unit Price Normalization to Ounces ($/oz)**
  - *Chosen Approach*: Store weights internally in standard fluid or dry ounces (oz), automatically converting lbs (1 lb = 16 oz), grams, or kilograms. The UI renders both the explicit $/oz and $/lb for instant clarity.
  - *Why*: Eliminates deceptive packaging sizes between stores (e.g. 19.2 oz vs 16 oz packs).
- **Decision 2: Offline-First Room Architecture + Lightweight Real-Time Sync**
  - *Chosen Approach*: Android Room database serves as the single source of truth for 100% offline access and instant responsiveness in grocery stores without cell reception. A background sync service synchronizes pending modifications using the 6-character code room.
  - *Why*: Grocery stores are notorious for cellular dead zones; offline availability is an absolute requirement.
- **Decision 3: Curated Preloaded Circulars + User Flyer Customizer**
  - *Chosen Approach*: Bundled dataset with realistic, active weekly circular deals and BOGO specials for Publix, Aldi, Walmart, and Winn-Dixie (including authentic BOGO mechanics), paired with an in-app deal editor so users can add their neighborhood flyer deals.
  - *Why*: Real-time web scrapers for supermarket circulars frequently break due to anti-bot measures and geolocation CAPTCHAs. Preloaded schemas with user customization guarantee reliable operation.
- **Decision 4: Barcode Scanning with ML Kit + Manual UPC Fallback**
  - *Chosen Approach*: Use Google ML Kit Barcode Scanning via CameraX, paired with an instant manual entry option and mock pantry lookup dictionary (popular groceries like cereals, canned goods, pasta, milk).
  - *Why*: Fast, zero-lag scanning that works without external paid API keys.

---

## 4. Technical Architecture & Data Strategy

### System Architecture Diagram

```
┌─────────────────────────────────────────────────────────────────┐
│                       Jetpack Compose UI                        │
│  ┌───────────────┐ ┌────────────────┐ ┌──────────────────────┐  │
│  │ ShoppingList  │ │ StoreCompare   │ │ WeeklyCirculars/BOGO │  │
│  │ Screen        │ │ Screen ($/oz)  │ │ Screen               │  │
│  └───────┬───────┘ └───────┬────────┘ └──────────┬───────────┘  │
│  ┌───────┴───────┐ ┌───────┴────────┐ ┌──────────┴───────────┐  │
│  │ BarcodeScanner│ │ BudgetHUD      │ │ ExportCSV / SyncCode │  │
│  └───────┬───────┘ └───────┬────────┘ └──────────┬───────────┘  │
└──────────┼─────────────────┼─────────────────────┼──────────────┘
           ▼                 ▼                     ▼
┌─────────────────────────────────────────────────────────────────┐
│               ShoppingListViewModel & State Flows               │
│  - itemsFlow: Flow<List<ShoppingItem>>                          │
│  - activeStoreFilter: StateFlow<Store?>                         │
│  - storePrices: StateFlow<Map<String, List<StorePrice>>>        │
│  - circularDeals: StateFlow<List<CircularDeal>>                 │
│  - budgetState: StateFlow<TripBudget>                           │
│  - syncStatus: StateFlow<SyncState>                             │
└────────────────────────────────┬────────────────────────────────┘
                                 │
           ┌─────────────────────┴─────────────────────┐
           ▼                                           ▼
┌────────────────────────────────────┐ ┌───────────────────────────────┐
│     Room Local Database (SQLite)   │ │  SyncEngine & Share Manager   │
│ - ShoppingItemDao                  │ │ - 6-character room pairing    │
│ - StorePriceDao                    │ │ - Delta change tracking       │
│ - CircularDealDao                  │ │ - CSV Exporter (Intent/File)  │
│ - TripBudgetDao                    │ │ - Local Sale Alert Scheduler  │
└────────────────────────────────────┘ └───────────────────────────────┘
```

### Data Models & Entities

1. **`ShoppingItem`**:
   - `id: String` (UUID)
   - `name: String` (e.g. "Boneless Chicken Breast")
   - `category: GroceryCategory` (PRODUCE, DAIRY, MEAT, PANTRY, BEVERAGES, FROZEN, BAKERY, OTHER)
   - `quantity: Double` (e.g. 2.0)
   - `unit: MeasurementUnit` (OZ, LB, PIECES, GALLON, CAN, LOAF, PKG)
   - `weightInOz: Double` (normalized weight for $/oz calculation)
   - `isChecked: Boolean`
   - `targetStore: String?` (e.g. "Publix", "Aldi", null for all)
   - `isFavorite: Boolean`
   - `barcode: String?`
   - `notes: String`
   - `listCode: String` (sync room identifier)
   - `updatedAt: Long`

2. **`StorePrice`**:
   - `id: String`
   - `itemName: String`
   - `storeName: String` (Walmart, Publix, Winn-Dixie, Aldi)
   - `packagePrice: Double` (e.g. $5.99)
   - `packageOz: Double` (e.g. 32.0 oz)
   - `pricePerOz: Double` (derived: packagePrice / packageOz)
   - `pricePerLb: Double` (derived: pricePerOz * 16.0)
   - `isBogo: Boolean` (Buy One Get One Free)
   - `bogoDetails: String?`
   - `validUntil: Long?`

3. **`CircularDeal`**:
   - `id: String`
   - `storeName: String`
   - `title: String`
   - `dealType: DealType` (BOGO, ROLLBACK, WEEKLY_SPECIAL, MULTI_BUY)
   - `discountedPrice: Double`
   - `regularPrice: Double`
   - `unitSize: String`
   - `effectivePricePerOz: Double`
   - `validFrom: Long`
   - `validTo: Long`

4. **`TripBudget`**:
   - `storeName: String`
   - `targetBudget: Double`
   - `spentTotal: Double`
   - `tripDate: Long`

### Interactive Component & State Mapping

- **Quick Add Bar**: User types name, taps quantity `+ / -`, selects category & unit; immediately inserts into Room and updates the active list.
- **Store Filter Chips**: Tapping `Publix` shows only items marked for Publix or items where Publix currently has active BOGO deals.
- **Store Comparison Modal**: Tapping any grocery item expands comparison cards ranking Walmart, Publix, Aldi, and Winn-Dixie from lowest $/oz to highest $/oz.
- **Circular Sale Alerts**: Background worker / scheduler checks favorites against circulars and posts in-app badge alerts or Android notifications.
- **CSV Export**: Uses Android Storage Access Framework / FileProvider to generate and share a `.csv` file directly to email, drive, or messaging apps.
