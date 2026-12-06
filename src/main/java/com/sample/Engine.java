package com.sample;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

import org.kie.api.KieBase;
import org.kie.api.KieServices;
import org.kie.api.definition.type.FactType;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;

public class Engine {
    private static final String PKG = "com.sample.rules";

    private final KieSession session;
    private final FactType askType;
    private final FactType answerType;
    private final FactType recType;
    private Object pendingAsk;

    public Engine() {
        KieContainer kc = KieServices.Factory.get().getKieClasspathContainer();
        KieBase kb = kc.getKieBase("youtubeBase");
        session = kc.newKieSession("youtubeSession");
        askType = kb.getFactType(PKG, "Ask");
        answerType = kb.getFactType(PKG, "Answer");
        recType = kb.getFactType(PKG, "Recommendation");
    }

    @SuppressWarnings("unchecked")
    public Question nextQuestion() {
        session.fireAllRules();
        for (Object o : session.getObjects(f -> askType.getFactClass().isInstance(f))) {
            Question q = new Question();
            q.id = (String) askType.get(o, "question");
            q.type = (String) askType.get(o, "type");
            q.options = new ArrayList<>((List<String>) askType.get(o, "options"));
            pendingAsk = o;
            return q;
        }
        return null;
    }

    public void answer(Question q, List<String> values) throws ReflectiveOperationException {
        session.delete(session.getFactHandle(pendingAsk));
        pendingAsk = null;
        for (String v : values) {
            Object a = answerType.newInstance();
            answerType.set(a, "question", q.id);
            answerType.set(a, "value", v);
            session.insert(a);
        }
    }

    public List<String> recommendations() {
        TreeSet<String> result = new TreeSet<>();
        for (Object o : session.getObjects(f -> recType.getFactClass().isInstance(f))) {
            result.add((String) recType.get(o, "channel"));
        }
        return new ArrayList<>(result);
    }

    public void dispose() {
        session.dispose();
    }
}