package com.example.netwatch.infra.callbacks;

import com.example.netwatch.objects.Machine;
import java.util.List;

public interface scanCallback {
    void onCompleted(List<Machine> machines, List<Exception> warnings);
    void onError(Exception exception);
}
