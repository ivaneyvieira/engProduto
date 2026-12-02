package br.com.astrosoft.framework.model

import br.com.astrosoft.framework.model.exceptions.EModelFail
import br.com.astrosoft.framework.util.SystemUtils.readFile
import br.com.astrosoft.framework.util.format
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import org.simpleflatmapper.sql2o.SfmResultSetHandlerFactoryBuilder
import org.sql2o.Connection
import org.sql2o.Query
import org.sql2o.Sql2o
import java.time.LocalDate
import kotlin.reflect.KClass
import kotlin.time.Duration
import kotlin.time.measureTime

typealias QueryHandler = Query.() -> Unit

open class QueryDB(database: DatabaseConfig) {
  private val sql2o: Sql2o
  
  init {
    try {
      Class.forName(database.driver)
      this.sql2o = Sql2o(database.url, database.user, database.password)
    } catch (e: Exception) {
      throw RuntimeException(e)
    }
  }
  
  private suspend fun scriptSQLFlow(con: Connection, stratments: List<String>, lambda: QueryHandler = {}) =
    withContext(Dispatchers.IO) {
      try {
        stratments.forEach { sql ->
          val query = con.createQueryConfig(sql)
          query.lambda()
          query.executeUpdate()
        }
      } catch (e: Exception) {
        failDB(e.message)
      }
    }
  
  protected fun <T : Any> queryFlow(file: String, classes: KClass<T>, lambda: QueryHandler = {}) = flow {
    val statements = toStratments(file)
    if (statements.isEmpty()) return@flow
    val lastIndex = statements.lastIndex
    val querySql = statements[lastIndex]
    val updates = if (statements.size > 1) statements.subList(0, lastIndex) else emptyList()
    try {
      val con = sql2o.beginTransaction()
      scriptSQLFlow(con, updates, lambda)
      
      val iterator = querySequence(con, querySql, lambda, classes)
      
      iterator.collect { row ->
        emit(row)
      }
      con.commit()
      con.close()
    } catch (e: Exception) {
      failDB(e.message)
    }
  }.flowOn(Dispatchers.IO)
  
  private fun <T : Any> querySequence(con: Connection, querySql: String, lambda: QueryHandler, classes: KClass<T>) =
    flow<T> {
      val query = con.createQueryConfig(querySql).also { q ->
        q.lambda()
      }
      
      val iterator = query.executeAndFetchLazy(classes.java)
      iterator.forEach { row ->
        emit(row)
      }
    }
  
  protected fun <T : Any> query(
      file: String, classes: KClass<T>, sqlLazy: SqlLazy = SqlLazy(), lambda: QueryHandler = {}): List<T> {
    val statements = toStratments(file)
    if (statements.isEmpty()) return emptyList()
    val lastIndex = statements.lastIndex
    val query = statements[lastIndex] + " " + sqlLazy.toSQL()
    val updates = if (statements.size > 1) statements.subList(0, lastIndex) else emptyList()
    return transaction { con ->
      scriptSQL(con, updates, lambda)
      val ret: List<T> = querySQL(con, query, classes, lambda)
      ret
    }
  }
  
  protected suspend fun <T : Any> querySuspend(
      file: String, classes: KClass<T>, sqlLazy: SqlLazy = SqlLazy(), lambda: QueryHandler = {}): List<T> {
    val statements = toStratments(file)
    if (statements.isEmpty()) return emptyList()
    val lastIndex = statements.lastIndex
    val query = statements[lastIndex] + " " + sqlLazy.toSQL()
    val updates = if (statements.size > 1) statements.subList(0, lastIndex) else emptyList()
    return transactionSuspend { con ->
      this.scriptSQLSuspend(con, updates, lambda)
      val ret: List<T> = querySQL(con, query, classes, lambda)
      ret
    }
  }
  
  protected fun <R : Any> querySerivce(
      file: String, complemento: String?, lambda: QueryHandler = {}, result: (Query) -> R): R {
    val statements = toStratments(file, complemento)
    val lastIndex = statements.lastIndex
    val query = statements[lastIndex]
    val updates = if (statements.size > 1) statements.subList(0, lastIndex) else emptyList()
    return transaction { con ->
      scriptSQL(con, updates, lambda)
      val q = querySQLResult(con, query, lambda)
      result(q)
    }
  }
  
  private fun Connection.createQueryConfig(sql: String?): Query {
    val query = createQuery(sql)
    query.isAutoDeriveColumnNames = true
    query.resultSetHandlerFactoryBuilder = SfmResultSetHandlerFactoryBuilder()
    return query
  }
  
  private fun querySQLResult(con: Connection, sql: String?, lambda: QueryHandler = {}): Query {
    val query = con.createQueryConfig(sql)
    query.lambda()
    return query
  }
  
  private fun <T : Any> querySQL(
      con: Connection, sql: String?, classes: KClass<T>, lambda: QueryHandler = {}): List<T> {
    try {
      val query = con.createQueryConfig(sql)
      query.lambda()
      println(sql)
      return query.executeAndFetch(classes.java)
    } catch (e: Exception) {
      failDB(e.message)
    }
  }
  
  protected fun script(file: String, lambda: QueryHandler = {}) {
    val stratments = toStratments(file)
    transaction { con ->
      scriptSQL(con, stratments, lambda)
    }
  }
  
  protected fun script(file: String, lambda: List<QueryHandler>) {
    val stratments = toStratments(file)
    transaction { con ->
      scriptSQL(con, stratments, lambda)
    }
  }
  
  fun toStratments(file: String, complemento: String? = null): List<String> {
    val sql = if (file.startsWith("/")) readFile(file)
    else file
    val sqlComplemento = if (complemento == null) sql else "$sql\n$complemento"
    return sqlComplemento.split(";").filter { it.isNotBlank() || it.isNotEmpty() }
  }
  
  private fun addLog(appName: String, tipo: String, sqlStatements: String, tempo: Double) {
    try {
      val sql = "/sqlSaci/logInsert.sql"
      script(sql) {
        addOptionalParameter("appName", appName)
        addOptionalParameter("tipo", tipo)
        addOptionalParameter("sqlStatements", sqlStatements)
        addOptionalParameter("tempo", tempo)
      }
    } catch (e: Throwable) {
      e.printStackTrace()
    }
  }
  
  private fun scriptSQL(con: Connection, stratments: List<String>, lambda: QueryHandler = {}) {
    try {
      val stratmentsParam = StringBuilder()
      
      val tempoExecucao = measureTime {
        stratments.forEach { sql ->
          val query = executeScript(con, sql, lambda)
          val sqlParam = sqlParam(sql, query)
          stratmentsParam.append(sqlParam).append(";")
          println(sqlParam)
        }
      }
      saveLog(tempoExecucao, stratmentsParam)
    } catch (e: Exception) {
      e.printStackTrace()
      failDB(e.message)
    }
  }
  
  
  private suspend fun scriptSQLSuspend(con: Connection, stratments: List<String>, lambda: QueryHandler = {}) {
    try {
      val stratmentsParam = StringBuilder()
      
      val tempoExecucao = measureTime {
        stratments.forEach { sql ->
          val query = executeScriptSuspend(con, sql, lambda)
          val sqlParam = sqlParam(sql, query)
          stratmentsParam.append(sqlParam).append(";")
          println(sqlParam)
        }
      }
      saveLog(tempoExecucao, stratmentsParam)
    } catch (e: Exception) {
      e.printStackTrace()
      failDB(e.message)
    }
  }
  
  
  private fun saveLog(tempoExecucao: Duration, stratmentsParam: StringBuilder) {
    if (tempoExecucao.inWholeSeconds > TEMPO_LOG) {
      val tempo = tempoExecucao.inWholeMilliseconds * 1.00 / 1000.00
      val sql = stratmentsParam.toString()
      addLog(appName = "engEstoque", tipo = "SQL", sqlStatements = sql, tempo = tempo)
    }
  }
  
  private fun QueryDB.sqlParam(sql: String, query: Query): String {
    var sqlParam = sql
    query.parametros.forEach { (name, value) ->
      val param = ":$name"
      if (sqlParam.contains(param)) {
        sqlParam = sqlParam.replace(param, value)
      }
    }
    return sqlParam
  }
  
  private fun executeScript(con: Connection, sql: String, lambda: QueryHandler): Query {
    val query = con.createQueryConfig(sql)
    query.parametros.clear()
    query.lambda()
    query.executeUpdate()
    return query
  }
  
  private suspend fun executeScriptSuspend(con: Connection, sql: String, lambda: QueryHandler): Query {
    return withContext(Dispatchers.IO) {
      ensureActive()
      executeScript(con, sql, lambda)
    }
  }
  
  private fun scriptSQL(con: Connection, stratments: List<String>, lambda: List<QueryHandler>) {
    try {
      stratments.forEach { sql ->
        val query = con.createQueryConfig(sql)
        lambda.forEach { lamb ->
          query.lamb()
          query.executeUpdate() //println(sql)
        }
      }
    } catch (e: Exception) {
      failDB(e.message)
    }
  }
  
  val mapNames = mutableMapOf<String, MutableMap<String, String>>()
  
  val Query.parametros: MutableMap<String, String>
    get() = mapNames.getOrPut(this.name) { mutableMapOf() }
  
  fun Query.addOptionalParameter(name: String, value: Any?): Query {
    if (this.paramNameToIdxMap.containsKey(name)) this.addParameter(name, value)
    this.parametros[name] = "'$value'"
    return this
  }
  
  fun Query.addOptionalParameter(name: String, value: String): Query {
    if (this.paramNameToIdxMap.containsKey(name)) this.addParameter(name, value)
    this.parametros[name] = "'$value'"
    return this
  }
  
  fun Query.addOptionalParameter(name: String, value: LocalDate): Query {
    if (this.paramNameToIdxMap.containsKey(name)) this.addParameter(name, value)
    this.parametros[name] = "'${value.format("yyyy-MM-dd")}'"
    return this
  }
  
  fun Query.addOptionalParameter(name: String, value: ByteArray): Query {
    if (this.paramNameToIdxMap.containsKey(name)) this.addParameter(name, value)
    this.parametros[name] = "BYTEARRAY"
    return this
  }
  
  //fun Query.addOptionalParameter(name: String, value: Int?): Query {
  //  if (this.paramNameToIdxMap.containsKey(name)) this.addParameter(name, value)
  //  return this
  // }
  
  @JvmName("addOptionalParameterString")
  fun Query.addOptionalParameter(name: String, value: List<String>): Query {
    if (this.paramNameToIdxMap.containsKey(name)) this.addParameter(name, value)
    this.parametros[name] = value.joinToString(",")
    return this
  }
  
  @JvmName("addOptionalParameterInt")
  fun Query.addOptionalParameter(name: String, value: List<Int>): Query {
    if (this.paramNameToIdxMap.containsKey(name)) this.addParameter(name, value)
    this.parametros[name] = value.joinToString(",")
    return this
  }
  
  fun Query.addOptionalParameter(name: String, value: Long): Query {
    if (this.paramNameToIdxMap.containsKey(name)) this.addParameter(name, value)
    this.parametros[name] = "$value"
    return this
  }
  
  fun Query.addOptionalParameter(name: String, value: Boolean): Query {
    if (this.paramNameToIdxMap.containsKey(name)) this.addParameter(name, value)
    this.parametros[name] = value.let { if (value) "1" else "0" }
    return this
  }
  
  fun Query.addOptionalParameter(name: String, value: Double): Query {
    if (this.paramNameToIdxMap.containsKey(name)) this.addParameter(name, value)
    this.parametros[name] = "$value"
    return this
  }
  
  protected fun <T> transaction(block: (Connection) -> T): T {
    return sql2o.beginTransaction().use { con ->
      val ret = block(con)
      con.commit()
      ret
    }
  }
  
  protected suspend fun <T> transactionSuspend(block: suspend (Connection) -> T): T {
    return sql2o.beginTransaction().use { con ->
      val ret = block(con)
      con.commit()
      ret
    }
  }
  
}

data class ScripyUpdate(val query: Query, val queryText: String)
data class DatabaseConfig(val url: String, val user: String, val password: String, val driver: String)

fun failDB(message: String?): Nothing {
  throw EModelFail(message)
}

private const val TEMPO_LOG = 5
