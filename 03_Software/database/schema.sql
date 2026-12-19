-- Esquema de la base de datos SQLite del Sistema de Pedidos.
-- La aplicación lo ejecuta automáticamente al abrir la base por primera vez.
-- También puede ejecutarse a mano: sqlite3 datos/tienda.db < database/schema.sql

CREATE TABLE IF NOT EXISTS productos (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    sku           TEXT    NOT NULL UNIQUE,
    categoria     TEXT    NOT NULL CHECK (categoria IN ('TENIS', 'PERFUME')),
    nombre        TEXT    NOT NULL,
    marca         TEXT    NOT NULL,
    precio        TEXT    NOT NULL,
    stock         INTEGER NOT NULL CHECK (stock >= 0),
    talla         REAL,
    color         TEXT,
    mililitros    INTEGER,
    concentracion TEXT
);

CREATE TABLE IF NOT EXISTS clientes (
    id        INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre    TEXT NOT NULL,
    telefono  TEXT NOT NULL UNIQUE,
    correo    TEXT
);

CREATE TABLE IF NOT EXISTS pedidos (
    id         INTEGER PRIMARY KEY AUTOINCREMENT,
    cliente_id INTEGER NOT NULL REFERENCES clientes (id),
    fecha      TEXT    NOT NULL,
    estado     TEXT    NOT NULL CHECK (estado IN ('REGISTRADO', 'PAGADO', 'ENVIADO', 'ENTREGADO', 'CANCELADO')),
    subtotal   TEXT    NOT NULL,
    descuento  TEXT    NOT NULL,
    iva        TEXT    NOT NULL,
    total      TEXT    NOT NULL
);

CREATE TABLE IF NOT EXISTS lineas_pedido (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    pedido_id       INTEGER NOT NULL REFERENCES pedidos (id) ON DELETE CASCADE,
    sku             TEXT    NOT NULL,
    nombre_producto TEXT    NOT NULL,
    cantidad        INTEGER NOT NULL CHECK (cantidad BETWEEN 1 AND 10),
    precio_unitario TEXT    NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_pedidos_estado ON pedidos (estado);
CREATE INDEX IF NOT EXISTS idx_pedidos_cliente ON pedidos (cliente_id);
CREATE INDEX IF NOT EXISTS idx_lineas_pedido ON lineas_pedido (pedido_id);
