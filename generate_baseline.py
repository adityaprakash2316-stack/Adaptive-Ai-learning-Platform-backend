import re
import os
import glob

MODEL_DIR = "/home/claude/work/combined/src/main/java/com/smart/tutor/model"

TYPE_MAP = {
    "Long": "BIGINT",
    "long": "BIGINT",
    "Integer": "INT",
    "int": "INT",
    "Double": "DOUBLE",
    "double": "DOUBLE",
    "Boolean": "BIT(1)",
    "boolean": "BIT(1)",
    "LocalDateTime": "DATETIME(6)",
    "LocalDate": "DATE",
    "String": "VARCHAR(255)",
}

ENUM_TYPES = {"Difficulty", "Outcome", "Role", "Type"}


def strip_comments(src):
    src = re.sub(r"/\*.*?\*/", "", src, flags=re.S)
    src = re.sub(r"//.*", "", src)
    return src


def camel_to_snake(name):
    s = re.sub(r'(?<!^)(?=[A-Z])', '_', name)
    return s.lower()


def parse_entity(path):
    raw = open(path, encoding="utf-8").read()
    src = strip_comments(raw)

    if "@Entity" not in src:
        return None

    table_match = re.search(r'@Table\(\s*name\s*=\s*"([^"]+)"(.*?)\)\s*\n\s*public class', src, re.S)
    if not table_match:
        table_match = re.search(r'@Table\(\s*name\s*=\s*"([^"]+)".*?\)', src, re.S)
    table_name = table_match.group(1) if table_match else camel_to_snake(os.path.basename(path)[:-5])
    table_annotation_block = table_match.group(0) if table_match else ""

    indexes = []
    for idx in re.finditer(r'@Index\(\s*name\s*=\s*"([^"]+)"\s*,\s*columnList\s*=\s*"([^"]+)"\s*\)', table_annotation_block):
        indexes.append((idx.group(1), idx.group(2)))

    class_body_match = re.search(r'public class \w+\s*\{(.*)\}\s*$', src, re.S)
    body = class_body_match.group(1) if class_body_match else src

    field_pattern = re.compile(
        r'((?:@\w+(?:\([^)]*\))?\s*)*)'
        r'private\s+([\w<>\[\]]+)\s+(\w+)\s*(?:=\s*[^;]+)?;',
        re.S
    )

    columns = []
    for m in field_pattern.finditer(body):
        annotations_block, java_type, field_name = m.groups()

        if "static" in annotations_block or field_name in ("serialVersionUID",):
            continue

        is_id = "@Id" in annotations_block
        is_lob = "@Lob" in annotations_block
        is_enumerated = "@Enumerated" in annotations_block
        is_generated = "@GeneratedValue" in annotations_block

        col_name_match = re.search(r'@Column\(([^)]*)\)', annotations_block)
        col_name = None
        nullable = True
        unique = False
        length = None
        updatable = True
        if col_name_match:
            attrs = col_name_match.group(1)
            name_m = re.search(r'name\s*=\s*"([^"]+)"', attrs)
            if name_m:
                col_name = name_m.group(1)
            if re.search(r'nullable\s*=\s*false', attrs):
                nullable = False
            if re.search(r'unique\s*=\s*true', attrs):
                unique = True
            length_m = re.search(r'length\s*=\s*(\d+)', attrs)
            if length_m:
                length = int(length_m.group(1))
            if re.search(r'updatable\s*=\s*false', attrs):
                updatable = False

        if col_name is None:
            col_name = camel_to_snake(field_name)

        if is_id:
            nullable = False

        if is_enumerated:
            sql_type = f"VARCHAR({length or 255})"
        elif is_lob:
            sql_type = "LONGTEXT"
        elif java_type == "String":
            sql_type = f"VARCHAR({length or 255})"
        elif java_type in TYPE_MAP:
            sql_type = TYPE_MAP[java_type]
        elif java_type in ENUM_TYPES:
            sql_type = f"VARCHAR({length or 255})"
        else:
            sql_type = f"VARCHAR({length or 255})"

        columns.append({
            "field": field_name,
            "column": col_name,
            "type": sql_type,
            "nullable": nullable,
            "unique": unique,
            "is_id": is_id,
            "is_generated": is_generated,
        })

    return {
        "table": table_name,
        "columns": columns,
        "indexes": indexes,
        "source_file": os.path.basename(path),
    }


def render_table(entity):
    lines = [f"CREATE TABLE {entity['table']} ("]
    col_lines = []
    pk_col = None
    for col in entity["columns"]:
        parts = [f"    {col['column']} {col['type']}"]
        if col["is_id"] and col["is_generated"]:
            parts.append("AUTO_INCREMENT")
            pk_col = col["column"]
        if not col["nullable"]:
            parts.append("NOT NULL")
        if col["unique"] and not col["is_id"]:
            parts.append("UNIQUE")
        col_lines.append(" ".join(parts))
    if pk_col:
        col_lines.append(f"    PRIMARY KEY ({pk_col})")
    lines.append(",\n".join(col_lines))
    lines.append(") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;")
    sql = "\n".join(lines) + "\n"

    for idx_name, idx_cols in entity["indexes"]:
        sql += f"CREATE INDEX {idx_name} ON {entity['table']} ({idx_cols});\n"

    return sql


def main():
    files = sorted(glob.glob(os.path.join(MODEL_DIR, "*.java")))
    entities = []
    for f in files:
        entity = parse_entity(f)
        if entity:
            entities.append(entity)

    print(f"-- Parsed {len(entities)} entities")
    for e in entities:
        print(f"-- {e['source_file']} -> {e['table']} ({len(e['columns'])} columns, {len(e['indexes'])} indexes)")

    out_path = "/home/claude/work/combined/generated_baseline.sql"
    with open(out_path, "w", encoding="utf-8") as out:
        out.write("-- Auto-generated baseline schema (review before use)\n\n")
        for e in entities:
            out.write(f"-- {e['source_file']}\n")
            out.write(render_table(e))
            out.write("\n")

    print(f"\nWrote {out_path}")


if __name__ == "__main__":
    main()
