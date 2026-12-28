package Utils;

import jakarta.annotation.Priority;
import jakarta.inject.Inject;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.transaction.Transactional;

/**
 * Tomcat no trae JTA, así que nadie ejecuta @Transactional. Este interceptor CDI lo hace
 * sobre la transacción local del EntityManager. Si ya hay una abierta, se suma a ella.
 */
@Interceptor
@Transactional
@Priority(Interceptor.Priority.LIBRARY_BEFORE)
public class TransactionalInterceptor {

    @Inject
    private EntityManager em;

    @AroundInvoke
    public Object ejecutar(InvocationContext ctx) throws Exception {
        EntityTransaction tx = em.getTransaction();
        if (tx.isActive()) return ctx.proceed();
        tx.begin();
        try {
            Object resultado = ctx.proceed();
            tx.commit();
            return resultado;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        }
    }
}
