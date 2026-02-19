package org.hibernate.bugs;

import java.util.List;
import java.util.UUID;

import org.hibernate.cfg.AvailableSettings;
import org.hibernate.testing.bytecode.enhancement.CustomEnhancementContext;
import org.hibernate.testing.bytecode.enhancement.extension.BytecodeEnhanced;
import org.hibernate.testing.orm.junit.DomainModel;
import org.hibernate.testing.orm.junit.ServiceRegistry;
import org.hibernate.testing.orm.junit.SessionFactory;
import org.hibernate.testing.orm.junit.SessionFactoryScope;
import org.hibernate.testing.orm.junit.Setting;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * This template demonstrates how to develop a test case for Hibernate ORM, using its built-in unit test framework.
 * <p>
 * What's even better?  Fork hibernate-orm itself, add your test case directly to a module's unit tests, then
 * submit it as a PR!
 */
@DomainModel(
    annotatedClasses = {
        Parent.class,
        Child.class,
        Female.class,
        Male.class,
    }
)
@ServiceRegistry(
    // Add in any settings that are specific to your test.  See resources/hibernate.properties for the defaults.
    settings = {
        // For your own convenience to see generated queries:
        @Setting(name = AvailableSettings.SHOW_SQL, value = "true"),
        @Setting(name = AvailableSettings.FORMAT_SQL, value = "true"),
        // @Setting( name = AvailableSettings.GENERATE_STATISTICS, value = "true" ),

        // Other settings that will make your test case run under similar configuration that Quarkus is using by default:
        @Setting(name = AvailableSettings.PREFERRED_POOLED_OPTIMIZER, value = "pooled-lo"),
        @Setting(name = AvailableSettings.QUERY_PLAN_CACHE_MAX_SIZE, value = "2048"),
        @Setting(name = AvailableSettings.DEFAULT_NULL_ORDERING, value = "none"),
        @Setting(name = AvailableSettings.IN_CLAUSE_PARAMETER_PADDING, value = "true"),
        @Setting(name = AvailableSettings.SEQUENCE_INCREMENT_SIZE_MISMATCH_STRATEGY, value = "none"),
        @Setting(name = AvailableSettings.ORDER_UPDATES, value = "true"),

        // Add your own settings that are a part of your quarkus configuration:
        @Setting(name = AvailableSettings.DEFAULT_BATCH_FETCH_SIZE, value = "4"),
        @Setting(name = AvailableSettings.MAX_FETCH_DEPTH, value = "1"),
    }
)
@SessionFactory
@BytecodeEnhanced
@CustomEnhancementContext(QuarkusLikeEnhancementContext.class)
class QuarkusLikeORMUnitTestCase {

    @Test
    void hhh123Test(final SessionFactoryScope scope) {
        // this value has been computed as (DEFAULT_BATCH_FETCH_SIZE / 2) + 1,
        // since, to trigger the issue, it is required to load the entities in
        // two different sub-queries
        final int parents = 3;
        scope.inTransaction(session -> {
            for (int i = 0; i < parents; i++) {
                session.persist(
                    new Parent(UUID.randomUUID().toString())
                        .addChild(UUID.randomUUID().toString())
                        .addChild(UUID.randomUUID().toString())
                );
            }
        });
        scope.inTransaction(session -> {
            // read-only mode, together with "hibernate.max_fetch_depth" and "hibernate.default_batch_fetch_size",
            // will throw a null pointer exception
            session.setDefaultReadOnly(true);
            /*
            java.lang.NullPointerException: Cannot read the array length because "loadedState" is null

                at org.hibernate.sql.results.graph.entity.internal.EntityInitializerImpl.updateInitializedEntityInstance(EntityInitializerImpl.java:1527)
                at org.hibernate.sql.results.graph.entity.internal.EntityInitializerImpl.initializeInstance(EntityInitializerImpl.java:1512)
                at org.hibernate.sql.results.graph.entity.internal.EntityInitializerImpl.initializeInstance(EntityInitializerImpl.java:80)
                at org.hibernate.sql.results.internal.StandardRowReader.coordinateInitializers(StandardRowReader.java:239)
                at org.hibernate.sql.results.internal.StandardRowReader.readRow(StandardRowReader.java:137)
                at org.hibernate.sql.results.spi.ManagedResultConsumer.consume(ManagedResultConsumer.java:40)
                at org.hibernate.sql.results.spi.ManagedResultConsumer.consume(ManagedResultConsumer.java:20)
                at org.hibernate.sql.exec.internal.JdbcSelectExecutorStandardImpl.doExecuteQuery(JdbcSelectExecutorStandardImpl.java:211)
                at org.hibernate.sql.exec.internal.JdbcSelectExecutorStandardImpl.executeQuery(JdbcSelectExecutorStandardImpl.java:100)
                at org.hibernate.sql.exec.spi.JdbcSelectExecutor.executeQuery(JdbcSelectExecutor.java:63)
                at org.hibernate.loader.ast.internal.MultiKeyLoadChunker.processChunk(MultiKeyLoadChunker.java:143)
                at org.hibernate.loader.ast.internal.MultiKeyLoadChunker.processChunks(MultiKeyLoadChunker.java:93)
                at org.hibernate.loader.ast.internal.EntityBatchLoaderInPredicate.initializeEntities(EntityBatchLoaderInPredicate.java:129)
                at org.hibernate.loader.ast.internal.AbstractEntityBatchLoader.load(AbstractEntityBatchLoader.java:92)
                at org.hibernate.loader.ast.internal.AbstractEntityBatchLoader.load(AbstractEntityBatchLoader.java:52)
                at org.hibernate.loader.ast.internal.EntityBatchLoaderInPredicate.load(EntityBatchLoaderInPredicate.java:105)
                at org.hibernate.persister.entity.AbstractEntityPersister.doLoad(AbstractEntityPersister.java:3530)
                at org.hibernate.persister.entity.AbstractEntityPersister.load(AbstractEntityPersister.java:3519)
                at org.hibernate.event.internal.DefaultLoadEventListener.loadFromDatasource(DefaultLoadEventListener.java:576)
                at org.hibernate.event.internal.DefaultLoadEventListener.loadFromCacheOrDatasource(DefaultLoadEventListener.java:550)
                at org.hibernate.event.internal.DefaultLoadEventListener.load(DefaultLoadEventListener.java:534)
                at org.hibernate.event.internal.DefaultLoadEventListener.doLoad(DefaultLoadEventListener.java:520)
                at org.hibernate.event.internal.DefaultLoadEventListener.load(DefaultLoadEventListener.java:186)
                at org.hibernate.event.internal.DefaultLoadEventListener.proxyOrLoad(DefaultLoadEventListener.java:223)
                at org.hibernate.event.internal.DefaultLoadEventListener.doOnLoad(DefaultLoadEventListener.java:96)
                at org.hibernate.event.internal.DefaultLoadEventListener.onLoad(DefaultLoadEventListener.java:55)
                at org.hibernate.event.service.internal.EventListenerGroupImpl.fireEventOnEachListener(EventListenerGroupImpl.java:149)
                at org.hibernate.internal.SessionImpl.fireLoadNoChecks(SessionImpl.java:1291)
                at org.hibernate.internal.SessionImpl.internalLoad(SessionImpl.java:1057)
                at org.hibernate.sql.results.graph.entity.internal.AbstractBatchEntitySelectFetchInitializer.loadInstance(AbstractBatchEntitySelectFetchInitializer.java:297)
                at org.hibernate.sql.results.graph.entity.internal.BatchEntitySelectFetchInitializer.endLoading(BatchEntitySelectFetchInitializer.java:107)
                at org.hibernate.sql.results.graph.entity.internal.BatchEntitySelectFetchInitializer.endLoading(BatchEntitySelectFetchInitializer.java:26)
                at org.hibernate.sql.results.internal.StandardRowReader.finishUp(StandardRowReader.java:262)
                at org.hibernate.sql.results.spi.ListResultsConsumer.consume(ListResultsConsumer.java:165)
                at org.hibernate.sql.results.spi.ListResultsConsumer.consume(ListResultsConsumer.java:31)
                at org.hibernate.sql.exec.internal.JdbcSelectExecutorStandardImpl.doExecuteQuery(JdbcSelectExecutorStandardImpl.java:211)
                at org.hibernate.sql.exec.internal.JdbcSelectExecutorStandardImpl.executeQuery(JdbcSelectExecutorStandardImpl.java:100)
                at org.hibernate.sql.exec.spi.JdbcSelectExecutor.executeQuery(JdbcSelectExecutor.java:63)
                at org.hibernate.sql.exec.spi.JdbcSelectExecutor.list(JdbcSelectExecutor.java:137)
                at org.hibernate.query.sqm.internal.ConcreteSqmSelectQueryPlan.lambda$new$1(ConcreteSqmSelectQueryPlan.java:128)
                at org.hibernate.query.sqm.internal.ConcreteSqmSelectQueryPlan.withCacheableSqmInterpretation(ConcreteSqmSelectQueryPlan.java:427)
                at org.hibernate.query.sqm.internal.ConcreteSqmSelectQueryPlan.performList(ConcreteSqmSelectQueryPlan.java:355)
                at org.hibernate.query.sqm.internal.SqmQueryImpl.doList(SqmQueryImpl.java:374)
                at org.hibernate.query.spi.AbstractSelectionQuery.list(AbstractSelectionQuery.java:153)
                at org.hibernate.query.Query.getResultList(Query.java:121)
                at org.hibernate.bugs.QuarkusLikeORMUnitTestCase.lambda$hhh123Test$1(QuarkusLikeORMUnitTestCase.java:105)
                at org.hibernate.testing.orm.transaction.TransactionUtil.wrapInTransaction(TransactionUtil.java:72)
                at org.hibernate.testing.orm.transaction.TransactionUtil.inTransaction(TransactionUtil.java:41)
                at org.hibernate.testing.orm.junit.SessionFactoryExtension$SessionFactoryScopeImpl.inTransaction(SessionFactoryExtension.java:373)
                at org.hibernate.testing.orm.junit.SessionFactoryExtension$SessionFactoryScopeImpl.inTransaction(SessionFactoryExtension.java:350)
                at org.hibernate.bugs.QuarkusLikeORMUnitTestCase.hhh123Test(QuarkusLikeORMUnitTestCase.java:72)
             */
            final List<Parent> results = session.createQuery("from Parent", Parent.class).getResultList();
            Assertions.assertEquals(parents, results.size());
        });
    }
}
