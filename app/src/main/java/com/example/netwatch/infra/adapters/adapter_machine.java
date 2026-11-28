package com.example.netwatch.infra.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.netwatch.R;
import com.example.netwatch.objects.Machine;

import java.util.List;

public class adapter_machine extends RecyclerView.Adapter<adapter_machine.machineViewHolder> {

    //* Attributes  ____________________________________________________
    private List <Machine> machineList ;

    //* ==============================================================

    //! Constructors and Setters    ______________________________________


    public adapter_machine(List<Machine> machineList) {
        setMachineList( machineList );
    }

    public void setMachineList(List<Machine> machineList) {
        this.machineList = machineList;
    }

    //! ==============================================================

    //* Other Methods _________________________________________________

    public void machineAdd(Machine newMachine){
        //? Adds a single Host to the existing list
        machineList.addLast(newMachine);
    }

    public void machineAdd(List <Machine> newMachines ){
        //? Adds a list of hosts into the existing one

        for (Machine machine:newMachines) {
            machineAdd(machine);
        }
    }

    @NonNull
    @Override
    public machineViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.machine, parent, false);
        return new machineViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull machineViewHolder holder, int position) {
        Machine machineItem = machineList.get(position);

        holder.hostName.setText(machineItem.getHostname());
        holder.hostIP.setText(machineItem.getIpAddress().toString() );
        holder.hostPort.setText( String.valueOf(machineItem.getPort())  );
        //TODO: retouch the status text setter here
        holder.hostStatus.setText("Up !");
    }

    @Override
    public int getItemCount() {
        return  machineList.size();
    }

    public static class machineViewHolder extends RecyclerView.ViewHolder {
        TextView hostName, hostIP, hostPort,hostStatus;

        public machineViewHolder(@NonNull View itemView) {

            super(itemView);

            hostName            = itemView.findViewById(R.id.hostname);
            hostIP                  = itemView.findViewById(R.id.src_IP);
            hostPort              =  itemView.findViewById(R.id.src_Port);
            hostStatus          =  itemView.findViewById(R.id.status);
        }
    }
    //* ==============================================================

}
