import { createApp } from './app.js'
import { openDatabase } from './database.js'

const port = Number(process.env.PORT || 8080)
const db = openDatabase(process.env.DATABASE_PATH || 'data/streamapp.sqlite')
createApp(db).listen(port, '127.0.0.1', () => {
  console.log(`StreamApp API · http://127.0.0.1:${port}/api/movies`)
})
