package org.hibernate.bugs;

import java.util.List;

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
        Child.class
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
        @Setting(name = AvailableSettings.DEFAULT_BATCH_FETCH_SIZE, value = "1"),
        @Setting(name = AvailableSettings.MAX_FETCH_DEPTH, value = "1"),
    }
)
@SessionFactory
@BytecodeEnhanced
@CustomEnhancementContext(QuarkusLikeEnhancementContext.class)
class QuarkusLikeORMUnitTestCase {

    @Test
    void hhh123Test(final SessionFactoryScope scope) {
        scope.inTransaction(session -> {
            session.persist(
                new Parent("parent1")
                    .addChild("child1")
                    .addChild("child2")
                    .addChild("child3")
            );
            session.persist(
                new Parent("parent2")
                    .addChild("child4")
                    .addChild("child5")
                    .addChild("child6")
            );
            session.persist(
                new Parent("parent3")
                    .addChild("child7")
                    .addChild("child8")
                    .addChild("child9")
            );
            session.persist(
                new Parent("parent4")
                    .addChild("child10")
                    .addChild("child11")
                    .addChild("child12")
            );
        });
        scope.inTransaction(session -> {
            // read-only mode, together with "hibernate.max_fetch_depth" and "hibernate.default_batch_fetch_size"
            // will throw a null pointer exception
            session.setDefaultReadOnly(true);
            /*
            java.lang.NullPointerException: Cannot read the array length because "loadedState" is null

                at org.hibernate.sql.results.graph.entity.internal.EntityInitializerImpl.updateInitializedEntityInstance(EntityInitializerImpl.java:1527)
                at org.hibernate.sql.results.graph.entity.internal.EntityInitializerImpl.initializeInstance(EntityInitializerImpl.java:1512)
                at org.hibernate.sql.results.graph.entity.internal.EntityInitializerImpl.initializeInstance(EntityInitializerImpl.java:80)
                at org.hibernate.sql.results.internal.StandardRowReader.coordinateInitializers(StandardRowReader.java:239)
                at org.hibernate.sql.results.internal.StandardRowReader.readRow(StandardRowReader.java:137)
                at org.hibernate.sql.results.spi.ListResultsConsumer.read(ListResultsConsumer.java:243)
                at org.hibernate.sql.results.spi.ListResultsConsumer.readRows(ListResultsConsumer.java:233)
                at org.hibernate.sql.results.spi.ListResultsConsumer.consume(ListResultsConsumer.java:164)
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
                at org.hibernate.bugs.QuarkusLikeORMUnitTestCase.lambda$hhh123Test$1(QuarkusLikeORMUnitTestCase.java:68)
                at org.hibernate.testing.orm.transaction.TransactionUtil.wrapInTransaction(TransactionUtil.java:72)
                at org.hibernate.testing.orm.transaction.TransactionUtil.inTransaction(TransactionUtil.java:41)
                at org.hibernate.testing.orm.junit.SessionFactoryExtension$SessionFactoryScopeImpl.inTransaction(SessionFactoryExtension.java:373)
                at org.hibernate.testing.orm.junit.SessionFactoryExtension$SessionFactoryScopeImpl.inTransaction(SessionFactoryExtension.java:350)
                at org.hibernate.bugs.QuarkusLikeORMUnitTestCase.hhh123Test(QuarkusLikeORMUnitTestCase.java:64)
             */
            final List<Parent> results = session.createQuery("from Parent", Parent.class).getResultList();
            Assertions.assertEquals(4, results.size());
        });
    }
}
