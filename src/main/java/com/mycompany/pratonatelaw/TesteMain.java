package com.mycompany.pratonatelaw;

import org.junit.platform.engine.discovery.DiscoverySelectors;
import org.junit.platform.launcher.*;

import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;

import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;
import org.junit.platform.engine.TestExecutionResult;

public class TesteMain {

    public static void main(String[] args) {

        System.out.println("=====================================");
        System.out.println(" INICIANDO TESTES DO PRATO NA TELA ");
        System.out.println("=====================================\n");

        SummaryGeneratingListener summaryListener =
                new SummaryGeneratingListener();

        TestExecutionListener listener = new TestExecutionListener() {

            @Override
            public void executionStarted(TestIdentifier testIdentifier) {

                if (testIdentifier.isTest()) {
                    System.out.println("Executando: "
                            + testIdentifier.getDisplayName());
                }
            }

            @Override
            public void executionFinished(TestIdentifier testIdentifier,
                                          TestExecutionResult result) {

                if (testIdentifier.isTest()) {

                    switch (result.getStatus()) {

                        case SUCCESSFUL:
                            System.out.println("PASSOU\n");
                            break;

                        case FAILED:
                            System.out.println("FALHOU");
                            result.getThrowable().ifPresent(t ->
                                    System.out.println("Erro: "
                                            + t.getMessage()));
                            System.out.println();
                            break;

                        case ABORTED:
                            System.out.println("ABORTADO\n");
                            break;
                    }
                }
            }
        };

        LauncherDiscoveryRequest request =
                LauncherDiscoveryRequestBuilder.request()
                        .selectors(
                                DiscoverySelectors.selectClass(teste.class)
                        )
                        .build();

        Launcher launcher = LauncherFactory.create();

        launcher.registerTestExecutionListeners(listener, summaryListener);

        launcher.execute(request);

        TestExecutionSummary summary = summaryListener.getSummary();

        System.out.println("=====================================");
        System.out.println(" RESULTADO FINAL ");
        System.out.println("=====================================");

        System.out.println("Total: " + summary.getTestsFoundCount());
        System.out.println("Sucesso: " + summary.getTestsSucceededCount());
        System.out.println("Falhas: " + summary.getTestsFailedCount());
        System.out.println("Abortados: " + summary.getTestsAbortedCount());

        System.out.println("=====================================");
    }
}