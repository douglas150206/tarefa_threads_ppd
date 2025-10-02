
package br.com.exemplo;

import java.util.ArrayList;
import java.util.List;

class ListaCompartilhada {
    private List<Integer> lista;
    
    public ListaCompartilhada() {
        lista = new ArrayList<>();
    }

    // Região crítica: acesso compartilhado à lista
    public synchronized void adicionarValor(int valor) {
        lista.add(valor);
    }

    // Região crítica: leitura compartilhada da lista
    public synchronized Integer consumirValor() {
        if (!lista.isEmpty()) {
            return lista.remove(0);
        }
        return null;
    }

    public boolean listaVazia() {
        return lista.isEmpty();
    }
}

class ThreadAdicionar extends Thread {
    private ListaCompartilhada listaCompartilhada;

    public ThreadAdicionar(ListaCompartilhada listaCompartilhada) {
        this.listaCompartilhada = listaCompartilhada;
    }

    @Override
    public void run() {
        for (int i = 0; i < 10; i++) {
            listaCompartilhada.adicionarValor(i);
            System.out.println("Valor " + i + " adicionado à lista.");
            try {
                Thread.sleep(100); // Simula um processamento
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}

class ThreadConsumir extends Thread {
    private ListaCompartilhada listaCompartilhada;

    public ThreadConsumir(ListaCompartilhada listaCompartilhada) {
        this.listaCompartilhada = listaCompartilhada;
    }

    @Override
    public void run() {
        while (true) {
            Integer valor = listaCompartilhada.consumirValor();
            if (valor != null) {
                System.out.println("Valor consumido: " + valor);
            } else {
                if (listaCompartilhada.listaVazia()) {
                    break; // Sai do loop quando a lista estiver vazia
                }
            }
            try {
                Thread.sleep(200); // Simula o consumo com algum atraso
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}

public class Main {
    public static void main(String[] args) {
        ListaCompartilhada listaCompartilhada = new ListaCompartilhada();

        // Inicia as threads
        ThreadAdicionar t1 = new ThreadAdicionar(listaCompartilhada);
        ThreadConsumir t2 = new ThreadConsumir(listaCompartilhada);

        t1.start();
        t2.start();
    }
}
