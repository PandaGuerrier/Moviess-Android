package fr.juleslofficial.project_app.core.network;

import okhttp3.Call;

/** Un appel en cours. cancel() l'interrompt et garantit que le callback ne sera pas appelé. */
public final class ApiCall {

    private final Call call;

    ApiCall(Call call) {
        this.call = call;
    }

    public void cancel() {
        call.cancel();
    }

    public boolean isCanceled() {
        return call.isCanceled();
    }
}
