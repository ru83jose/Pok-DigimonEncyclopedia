# Pokémon X Digimon Encyclopedia

以 Jetpack Compose 打造的 Pokémon / Digimon 百科應用。專案透過共用程式碼、Hilt 依賴注入與 Build Variant 切換資料來源，目前預設風味為 Pokémon。

## 特色

- **Flavor 切換一鍵完成**：`pokemon` 與 `digimon` 共享核心模組、僅換品牌文案與 API，`pokemon` 為預設應用設定。
- **Clean Architecture + MVI**：資料層、領域層、展示層清楚分離；ViewModel 以 `StateFlow` 產生單一狀態來源，搭配意圖驅動畫面行為。
- **Hilt 全域依賴注入**：以 `SingletonComponent` 模組集中提供 Retrofit、Repository、UseCase、狀態控制等物件；`@HiltViewModel` 讓組合式導覽可直接使用 `hiltViewModel()`。
- **分頁與搜尋體驗**：列表支援懶加載、重新整理，並提供「從指定編號開始」搜尋功能，自動跳轉至命中的怪獸。
- **網路錯誤處理**：失敗時顯示 Snackbar 提示，支援重試與錯誤訊息清除。
- **鍵盤與焦點管理**：搜尋欄位會阻擋重複觸發，點擊畫面或工具列即可收合鍵盤，維持整體操作流暢。

## 環境需求

- Android Studio Ladybug 以上版本
- JDK 17
- Kotlin 2.0.21
- Compose BOM 2024.10.00
- Android SDK 24+

## 架構與檔案結構

```
app/
 ├─ src/
 │   ├─ main/
 │   │   ├─ java/self/interview/pokdigimonencyclopedia/
 │   │   │   ├─ data/         # API service、DTO、Repository 實作
 │   │   │   ├─ domain/       # Domain model、UseCase
 │   │   │   ├─ presentation/ # ViewModel、Compose UI、狀態定義
 │   │   │   └─ di/           # Hilt Module、Application 設定
 │   │   └─ res/              # 共用 UI 資源
 │   ├─ pokemon/              # Pokémon 風味資源（app name 等）
 │   └─ digimon/              # Digimon 風味資源
├─ FUNCTIONAL_SPEC.md         # 功能規格書
└─ README.md                  # 本說明文件
```

### 流程概覽

1. `MainActivity` 作為 `@AndroidEntryPoint`，載入 `EncyclopediaApp` Compose 樹。
2. `EncyclopediaApp` 使用 Navigation Compose 建立列表與詳情畫面路由。
3. `CreatureListViewModel` 透過 `GetCreaturesPageUseCase` 與 `CreatureSourceController` 控制分頁、搜尋、來源切換；列表畫面使用 `LazyVerticalGrid` 呈現。
4. 點選清單項目後導到 `CreatureDetailViewModel`，呼叫 `GetCreatureDetailUseCase` 取得內容，呈現於 `CreatureDetailScreen`。
5. Hilt 模組 `AppModule` 負責建立 Moshi、OkHttp、Retrofit、Repository 與 UseCase；`@HiltViewModel` 直接注入所需依賴。

## Build Variants

| Variant | `CREATURE_SOURCE` | `applicationIdSuffix` | `versionNameSuffix` | `app_name` |
| --- | --- | --- | --- | --- |
| `pokemonDebug` (default) | `POKEMON` | `.pokemon.debug` | `-pokemon-debug` | Pokémon Encyclopedia |
| `digimonDebug` | `DIGIMON` | `.digimon.debug` | `-digimon-debug` | Digimon Encyclopedia |

> Release 風味去除 `applicationIdSuffix`、`versionNameSuffix`：`pokemonRelease` 與 `digimonRelease`。

## 建置與執行

```bash
# Pokémon（預設）風味
./gradlew :app:assemblePokemonDebug

# Digimon 風味
./gradlew :app:assembleDigimonDebug
```

Android Studio 可於 Build Variants 面板切換 `pokemonDebug` 或 `digimonDebug` 後直接執行。若需命令列執行單元測試或 UI 測試，可搭配對應 flavor。

## API 資訊

- Pokémon：`https://pokeapi.co/api/v2/pokemon`，列表回傳 `count`、`next`、`previous`、`results`。
- Digimon：`https://digi-api.com/api/v1/digimon?page=X&pageSize=Y`，含 `content`、`pageable`、`totalElements` 等欄位（[官方範例](https://digi-api.com/api/v1/digimon?page=0&pageSize=24)）。
- 詳情：`https://pokeapi.co/api/v2/pokemon/{id-or-name}`、`https://digi-api.com/api/v1/digimon/{id}`。

## 主要組件

- `AppModule`：Hilt Module，提供 Moshi、OkHttp、Retrofit、Repository、UseCase、`CreatureSourceController`。
- `CreatureListViewModel`：負責分頁、搜尋、錯誤處理與來源切換，狀態以 `CreatureListState` 表示。
- `CreatureDetailViewModel`：載入單筆怪獸詳情並監控來源改變。
- `CreatureListScreen`：展示列表、搜尋列，處理鍵盤與滾動邏輯。
- `CreatureDetailScreen`：顯示怪獸詳情、類型標籤、錯誤/重新整理動作。

## 錯誤處理與 UX

- API／網路失敗：以 Snackbar 提示，可重試或切換來源。
- 搜尋失敗：根據情境顯示「請輸入有效的編號」或「找不到對應的怪獸」。
- 鍵盤與焦點：點擊 ToolBar 或畫面其他區域會收合鍵盤，避免遮蔽內容。

## 測試建議

1. 在 `pokemonDebug`、`digimonDebug` 下檢查列表、搜尋、詳情載入是否一致。
2. 模擬無網路與 API 錯誤，確認 Snackbar 提示與重試流程。
3. 在列表進行深度捲動，確保懶加載與搜尋後滾動指令正常工作。
4. 驗證鍵盤焦點：輸入搜尋字串，點擊畫面或工具列是否會收起鍵盤。

## 常見問題

| 問題 | 排查方式 |
| --- | --- |
| `UnknownHostException` | 檢查裝置網路狀態或代理設定，確認可連上 API 網域。 |
| `Required value ... missing` | 可能 API 欄位變動，請同步更新 DTO 與轉換程式。 |
| `Gradle` 找不到 JDK | 設定 `JAVA_HOME` 至 JDK 17，或於 Android Studio 指定。 |

## 後續規劃

- 加入 Room 快取與離線模式。
- 擴充搜尋條件／篩選器。
- 導入 UI 測試、自動化驗證。
- 進一步模組化（例如拆分 core、feature）。

---