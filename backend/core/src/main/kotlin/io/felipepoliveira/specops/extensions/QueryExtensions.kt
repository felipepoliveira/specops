

package io.felipepoliveira.specops.extensions

import jakarta.persistence.Query

@Suppress("UNCHECKED_CAST")
fun <T> Query.fetchAll(): Collection<T> {
    val resultList = this.resultList
    return resultList as Collection<T>
}
@Suppress("UNCHECKED_CAST")
fun <T> Query.fetchFirst(): T? {
    val resultList = this.resultList
    if (resultList.isEmpty()) return null
    return resultList[0] as T
}