package com.example.netwatch.infra.adapters;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.netwatch.R;
import com.example.netwatch.infra.data.memorySpace;
import com.example.netwatch.objects.Machine;

import java.util.List;
import java.util.Locale;

public class adapter_machine extends RecyclerView.Adapter<adapter_machine.machineViewHolder> {

    //* Attributes  ____________________________________________________
    private List <Machine> machineList ;

    private Locale appLocal = Locale.ENGLISH;

    private int     positiveStatusColor =   0xFF00AA9A;
    private String  positiveStatusText  =   "Up ! ദ്ദി( • ᴗ - ) ✧";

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

        //* Variables   ___________________________________________

        String remainingDiskSpace = memorySpace
                .KBToGB(machineItem.getMemSpaceRemainingKB());
        //* =======================================================

        holder.hostName.setText(machineItem.getHostname());
        holder.hostIP.setText(machineItem.getIpAddress().toString() );
        holder.hostPort.setText( String.format( appLocal,":%d",machineItem.getPort()) );
        holder.hostDiskSpace.setText( String.format(appLocal,"%s GB",remainingDiskSpace) );

        //TODO: retouch the status text setter here
        holder.hostStatus.setText(positiveStatusText);
        holder.hostStatus.setTextColor(positiveStatusColor);
    }

    @Override
    public int getItemCount() {
        return  machineList.size();
    }

    public static class machineViewHolder extends RecyclerView.ViewHolder {
        TextView hostName, hostIP, hostPort,hostStatus, hostDiskSpace;

        public machineViewHolder(@NonNull View itemView) {

            super(itemView);

            hostName            =   itemView.findViewById(R.id.hostname);
            hostIP              =   itemView.findViewById(R.id.src_IP);
            hostPort            =   itemView.findViewById(R.id.src_Port);
            hostStatus          =   itemView.findViewById(R.id.status);
            hostDiskSpace       =   itemView.findViewById(R.id.diskspace);
        }
    }
    //* ==============================================================

}
