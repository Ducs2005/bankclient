package org.example.bank;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class ClientCallbackImpl extends UnicastRemoteObject implements ClientCallback {
    private final BankApp app;

    protected ClientCallbackImpl(BankApp app) throws RemoteException {
        this.app = app;
    }

    @Override
    public void onReceiveTransfer(String fromUser, double amount) throws RemoteException {
        app.showMessage("💰 Đã nhận " + amount + " từ " + fromUser);
    }
}
