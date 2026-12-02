import json
import math
from pathlib import Path
import pandas as pd

ROOT = Path(__file__).resolve().parents[1]
csv_path = ROOT / "data/raw/전국통합식품영양성분정보_음식_표준데이터.csv"
json_out_path = ROOT / "data/foods_100.json"
csv_out_path = ROOT / "data/foods_100_cleaned.csv"
tsv_out_path = ROOT / "app/src/main/assets/foods.tsv"

# 1. Load CSV
df = pd.read_csv(csv_path, encoding="cp949", low_memory=False)

# 2. Exclude reference unit 100ml (keep 100g)
df_100g = df[df["영양성분함량기준량"] == "100g"].copy()

# 3. Filter rows with complete core nutrition data (에너지, 탄수화물, 단백질, 지방)
df_valid = df_100g[
    df_100g["식품명"].notna()
    & df_100g["에너지(kcal)"].notna()
    & df_100g["탄수화물(g)"].notna()
    & df_100g["단백질(g)"].notna()
    & df_100g["지방(g)"].notna()
].copy()

# 4. Exclude columns containing missing/null values
df_clean = df_valid.dropna(axis=1).copy()

# 5. Filter 밥류 to ONLY 쌀밥, 현미밥, 보리밥
df_rice = df_clean[
    (df_clean["식품대분류명"] == "밥류")
    & (df_clean["식품명"].isin(["쌀밥", "현미밥", "보리밥"]))
].copy()

# 6. Select up to 10 items per category with reproducible random sampling
df_non_rice = df_clean[df_clean["식품대분류명"] != "밥류"].copy()
df_non_rice["base_name"] = df_non_rice["식품명"].astype(str).str.split("_").str[0].str.strip()
df_non_rice["is_variant"] = df_non_rice["식품명"].str.contains("_", na=False) | df_non_rice["식품명"].str.contains("간편조리세트", na=False)

non_var = df_non_rice[~df_non_rice["is_variant"]].drop_duplicates(subset=["base_name"]).copy()

target_categories = [
    ("국 및 탕류", 10),
    ("찌개 및 전골류", 10),
    ("면 및 만두류", 10),
    ("구이류", 10),
    ("볶음류", 10),
    ("튀김류", 10),
    ("전·적 및 부침류", 10),
    ("조림류", 10),
    ("생채·무침류", 10),
    ("나물·숙채류", 7),
]

RANDOM_SEED = 42

selected_dfs = [df_rice]
for cat, quota in target_categories:
    pool = non_var[non_var["식품대분류명"] == cat]
    if len(pool) < quota:
        pool = df_non_rice[df_non_rice["식품대분류명"] == cat].drop_duplicates(subset=["식품명"])
    n_sample = min(quota, len(pool))
    take = pool.sample(n=n_sample, random_state=RANDOM_SEED)
    selected_dfs.append(take)

final_df = pd.concat(selected_dfs, ignore_index=True)

if "base_name" in final_df.columns:
    final_df = final_df.drop(columns=["base_name", "is_variant"])

# Validate before writing any output. Values are selected at 100g, not converted.
assert len(final_df) == 100, f"Expected 100 foods, got {len(final_df)}"
assert final_df["식품명"].str.strip().nunique() == 100, "Duplicate food names"
assert final_df["영양성분함량기준량"].eq("100g").all()
for column in ["에너지(kcal)", "탄수화물(g)", "단백질(g)", "지방(g)"]:
    values = pd.to_numeric(final_df[column], errors="raise")
    assert values.map(lambda v: math.isfinite(v) and v >= 0).all(), column
assert not final_df["식품명"].str.contains(r"[\t\r\n]", regex=True).any()

# Save full source columns in CSV and TSV
final_df.to_csv(csv_out_path, index=False, encoding="utf-8-sig")
final_df.to_csv(ROOT / "data/foods_100_cleaned.tsv", sep="\t", index=False, encoding="utf-8-sig")

# Save JSON format
records = []
for idx, (_, row) in enumerate(final_df.iterrows(), start=1):
    records.append({
        "id": f"food_{idx:03d}",
        "name": str(row["식품명"]).strip(),
        "category": str(row["식품대분류명"]).strip() if pd.notna(row["식품대분류명"]) else "기타",
        "servingBasisGrams": 100.0,
        "caloriesPer100g": round(float(row["에너지(kcal)"]), 2),
        "carbsPer100g": round(float(row["탄수화물(g)"]), 2),
        "proteinPer100g": round(float(row["단백질(g)"]), 2),
        "fatPer100g": round(float(row["지방(g)"]), 2),
        "source": str(row["출처명"]).strip() if pd.notna(row["출처명"]) else "식품의약품안전처",
    })

json_out_path.write_text(json.dumps(records, ensure_ascii=False, indent=2), encoding="utf-8")
print(f"Saved {len(final_df)} items to CSV ({csv_out_path}) and JSON ({json_out_path})")

# Keep the Android loader's six-column format and integer IDs.
app_data = pd.DataFrame({
    "id": range(1, len(final_df) + 1),
    "name": final_df["식품명"].str.strip(),
    "calories": final_df["에너지(kcal)"],
    "carbohydrate": final_df["탄수화물(g)"],
    "protein": final_df["단백질(g)"],
    "fat": final_df["지방(g)"],
})
app_data.to_csv(tsv_out_path, sep="\t", index=False, encoding="utf-8")
mapping = pd.DataFrame({"id": app_data["id"], "sourceFoodCode": final_df["식품코드"], "name": app_data["name"]})
mapping.to_csv(ROOT / "data/food_id_mapping.csv", index=False, encoding="utf-8-sig")
print(f"Saved {len(app_data)} foods to {tsv_out_path}")
