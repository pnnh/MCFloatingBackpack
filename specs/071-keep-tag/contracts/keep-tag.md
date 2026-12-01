# Contract: keep 标签与快速转出

## 预设

| id | 语言键 | 语义 |
|----|--------|------|
| `keep` | `tag.mcfloatingbackpack.preset.keep` | 禁止从面板 Ctrl 快速转出 |

## 行为

| 路径 | 是否跳过 `keep` 源 |
|------|-------------------|
| `TO_INVENTORY` / `handleAll` 转出 | 是（`tagsOf` 含 `keep`） |
| `TO_BACKPACK` 转入 | 否 |
| 普通点击 / Alt / Shift / 013 | 否 |

## 协议

仍使用既有 `quick_transfer` Payload；协议修订号不变。
