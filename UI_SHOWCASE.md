# 🐷 PiggyBite — Quiet Luxury & Thumb-Friendly Architecture Showcase

This document outlines the UI/UX overhaul of **PiggyBite**, optimized for one-handed thumb ergonomics (minimum 44–52dp touch targets, bottom-anchored sheets, vector icons) and styled with a warm Alabaster light theme, Obsidian dark theme, and Jade primary accents.

## 📱 Architecture & UI Flow

```mermaid
flowchart TD
    subgraph PiggyBite App UI & Ergonomic Architecture
        direction TB
        A[HomeScreen / Hero Card] -->|Quick Actions Slot| B[ActionButtonsRow: Quét QR, Chuyển tiền, Báo cáo]
        A --> C[WalletSummaryCard: Số dư, Ẩn/Hiện tiền, Thẻ ví]
        
        D[BottomNavBar] -->|Fixed Navigation Bar| E[Tổng quan | Lịch sử | Quét QR | Báo cáo | Cài đặt]
        
        F[Bottom Sheets / Dialogs] -->|Ergonomic Thumb Design| G[AddTransactionDialog: Mức tiền 50k/100k/500k, Bottom Sheet]
        F --> H[AddBankAccountDialog: Chọn ngân hàng, nút 52dp]
        
        I[Reports & Analytics] --> J[Segmented Control: Tổng quan | Lịch chi tiêu]
    end
```

## ✨ Key Ergonomic & Design Highlights

1. **Thumb-Friendly Touch Targets**: All primary buttons and interactive rows are sized at least 44–52dp with comfortable padding.
2. **Bottom Sheet Modals**: Transaction and Bank Account dialogs slide up from the bottom for easy one-handed reach on mobile devices.
3. **Quiet Luxury Palette**: Warm Alabaster (`#F9F9F8`) light background, deep Obsidian (`#121212`) dark background, paired with refined Jade accents (`#2E7D32` / `#4CAF50`).
4. **Zero AI Slop**: Clean native Jetpack Compose components with standard Material 3 icons (no raw emojis or inconsistent glyphs).

---
*Built with precision and care for the PiggyBite Android ecosystem.*
