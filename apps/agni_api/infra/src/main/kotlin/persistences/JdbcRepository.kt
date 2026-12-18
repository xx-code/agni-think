package persistences

import adapters.dto.QueryFilter
import adapters.dto.RepoList
import adapters.repositories.IQueryExtendBuilder
import adapters.repositories.IRepository
import adapters.repositories.IUnitOfWork
import domain.entities.Entity
import kotlinx.coroutines.runBlocking
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Component
import org.springframework.transaction.support.TransactionTemplate
import persistences.jbdc_model.JdbcModel
import java.util.UUID

abstract class JdbcRepository<TModel: JdbcModel, TEntity: Entity>(
    protected val storage: GenericStorage<TModel, UUID>,
    protected val modelMapper: IMapper<TModel, TEntity>,
    private val queryAdapter: JdbcQueryAdapter,
): IRepository<TEntity> {


    override fun create(entity: TEntity) {
        val model = modelMapper.toModel(entity)
        storage.save(model)
    }

    override fun createMany(entities: List<TEntity>) {
        val models = entities.map { modelMapper.toModel(it) }
        storage.saveAll(models)
    }


    override fun getAll(query: QueryFilter, queryExtend: IQueryExtendBuilder<TEntity>?): RepoList<TEntity> {
        var sort = Sort.unsorted()
        if (modelMapper.getSortField().isNotEmpty()) {
            if (query.sortBy.by.isNotBlank() && modelMapper.getSortField().contains(query.sortBy.by)) {
                val direction = if (query.sortBy.ascending) Sort.Direction.ASC else Sort.Direction.DESC
                sort = Sort.by(direction, query.sortBy.by)
            }
        }

        var pageable = Pageable.unpaged()
        if (!query.queryAll && query.offset >= 0 && query.limit > 0) {
            val pageIndex = query.offset / query.limit
            pageable = PageRequest.of(pageIndex, query.limit, sort)
        }

        if (queryExtend != null && queryExtend.getConditions().isNotEmpty()) {
            val results = queryAdapter.toSpecification(queryExtend, modelMapper, query)

            return RepoList(
                items = results.items.map { modelMapper.toDomain(it) },
                total = results.total
            )
        }

        val results = storage.findAll(pageable)
            .map(modelMapper::toDomain)
            .content

        return RepoList(
            items = results.toList(),
            total = storage.count()
        )
    }

    override fun getManyByIds(ids: Set<UUID>): List<TEntity> {
        val results = storage.findAllById(ids).map { modelMapper.toDomain(it)}.toList()

        return results
    }

    override fun get(id: UUID): TEntity? {
        val result = storage.findByIdOrNull(id)
        if (result != null) {
            return modelMapper.toDomain(result)
        }

        return null
    }

    override fun delete(id: UUID) {
        storage.deleteById(id)
    }

    override fun deleteManyBy(queryExtend: IQueryExtendBuilder<TEntity>) {
        val results = queryAdapter.toSpecification(queryExtend, modelMapper, QueryFilter.queryAll())
        if (results.items.isNotEmpty()) {
            storage.deleteAllById(results.items.map { it.id!! }.toSet())
        }
    }

    override fun deleteManyByIds(ids: Set<UUID>) {
        storage.deleteAllById(ids)
    }

    override fun update(entity: TEntity) {
        val model = modelMapper.toModel(entity)
        model.setAsExisting()
        storage.save(model)
    }

    override fun updateMany(entities: List<TEntity>) {
        val models = entities.map { modelMapper.toModel(it) }
        models.forEach { it.setAsExisting() }
        storage.saveAll(models)
    }

    override fun existsByName(name: String): Boolean {
        return false
    }

    override fun exist(queryExtend: IQueryExtendBuilder<TEntity>): Boolean {
        val res = queryAdapter.toSpecification(queryExtend, modelMapper, null)
        return res.items.isNotEmpty()
    }
}

@Component
class JdbcUnitOfWork(
    private val transactionTemplate: TransactionTemplate
): IUnitOfWork {
    override suspend fun <T> execute(block: suspend () -> T): T {
        return transactionTemplate.execute {
            runBlocking { block() }
        } ?: throw IllegalStateException("Transaction yielded no result")
    }
}
