import { DatabaseSync } from 'node:sqlite'
import { mkdirSync, readFileSync } from 'node:fs'
import { dirname } from 'node:path'

const sql = name => readFileSync(new URL(name, import.meta.url), 'utf8')

export function openDatabase(filename) {
  if (filename !== ':memory:') mkdirSync(dirname(filename), { recursive: true })
  const db = new DatabaseSync(filename)
  db.exec('PRAGMA foreign_keys = ON; PRAGMA busy_timeout = 5000; BEGIN IMMEDIATE')
  try {
    if (db.prepare('PRAGMA user_version').get().user_version === 0) {
      db.exec(sql('./schema.sql'))
      db.exec(sql('./demo.sql'))
      db.exec('PRAGMA user_version = 1')
    }
    db.exec('COMMIT')
    return db
  } catch (error) {
    db.exec('ROLLBACK')
    db.close()
    throw error
  }
}
