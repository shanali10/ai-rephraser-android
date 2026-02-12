package com.unionsai.airephraser.Adapters;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.speech.tts.TextToSpeech;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.unionsai.airephraser.Databases.DBHelper;
import com.unionsai.airephraser.Models.ChattingModel;
import com.unionsai.airephraser.R;
import com.unionsai.airephraser.databinding.ChattingSampleBinding;

import java.util.ArrayList;
import java.util.Locale;

public class ChattingAdapter extends RecyclerView.Adapter<ChattingAdapter.viewHolder> {

    ArrayList<ChattingModel> arrayList;
    Context context;
    TextToSpeech textToSpeech;
    Activity activity;


    public ChattingAdapter(ArrayList<ChattingModel> arrayList, Context context, Activity activity) {
        this.arrayList = arrayList;
        this.context = context;
        this.activity = activity;
    }

    public ChattingAdapter(ArrayList<ChattingModel> arrayList, Context context) {
        this.arrayList = arrayList;
        this.context = context;
    }

    @NonNull
    @Override
    public viewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.chatting_sample, parent, false);
        return new viewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull viewHolder holder, int position) {
        ChattingModel chattingModel = arrayList.get(position);
        holder.binding.userInputQstnText.setText(chattingModel.getUserInputQstnText());
        holder.binding.aiResponseText.setText(chattingModel.getAiResponseText());
//        holder.binding.loadingDotsAnimation.setVisibility(View.VISIBLE);


        // user prompt images
        holder.binding.userPromptCopy.setVisibility(View.VISIBLE);
        holder.binding.userPromptShare.setVisibility(View.VISIBLE);
        holder.binding.userPromptSpeak.setVisibility(View.VISIBLE);

        // response images
        holder.binding.copyResponse.setVisibility(View.VISIBLE);
        holder.binding.shareResponse.setVisibility(View.VISIBLE);
        holder.binding.speakResponse.setVisibility(View.VISIBLE);
        holder.binding.deleteIcon.setVisibility(View.VISIBLE);


        // clicking on user prompt images
        holder.binding.userPromptCopy.setOnClickListener(v -> {
            ClipboardManager clipboard = (ClipboardManager) holder.itemView.getContext().getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("text", chattingModel.getUserInputQstnText());
            clipboard.setPrimaryClip(clip);
            Toast.makeText(holder.itemView.getContext(), "Copied to clipboard", Toast.LENGTH_SHORT).show();

        });

        holder.binding.userPromptShare.setOnClickListener(v -> {
            Intent intent = new Intent();
            intent.setAction(Intent.ACTION_SEND);
            intent.putExtra(Intent.EXTRA_TEXT, chattingModel.getUserInputQstnText());
            intent.setType("text/plain");
            holder.itemView.getContext().startActivity(Intent.createChooser(intent, "Share text via"));
        });


        holder.binding.userPromptSpeak.setOnClickListener(v -> {
            holder.binding.userPromptStop.setVisibility(View.VISIBLE);
//            holder.binding.speakResponse.setVisibility(View.INVISIBLE);
            textToSpeech = new TextToSpeech(activity, i -> {
                if (i == TextToSpeech.SUCCESS) {
                    speakMethod(chattingModel.getUserInputQstnText());
                    Toast.makeText(context, "playing audio", Toast.LENGTH_SHORT).show();
                }

            });


        });

        holder.binding.userPromptStop.setOnClickListener(v -> {
            holder.binding.userPromptSpeak.setVisibility(View.VISIBLE);
            holder.binding.userPromptStop.setVisibility(View.INVISIBLE);
            textToSpeech.stop();
            Toast.makeText(context, "audio stopped", Toast.LENGTH_SHORT).show();
        });

        // clicking on ai response images
        holder.binding.copyResponse.setOnClickListener(v -> {
            ClipboardManager clipboard = (ClipboardManager) holder.itemView.getContext().getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("text", chattingModel.getAiResponseText());
            clipboard.setPrimaryClip(clip);
            Toast.makeText(holder.itemView.getContext(), "Copied to clipboard", Toast.LENGTH_SHORT).show();

        });

        holder.binding.shareResponse.setOnClickListener(v -> {
            Intent intent = new Intent();
            intent.setAction(Intent.ACTION_SEND);
            intent.putExtra(Intent.EXTRA_TEXT, chattingModel.getAiResponseText());
            intent.setType("text/plain");
            holder.itemView.getContext().startActivity(Intent.createChooser(intent, "Share text via"));
        });


        holder.binding.speakResponse.setOnClickListener(v -> {
            holder.binding.pauseResponse.setVisibility(View.VISIBLE);
//            holder.binding.speakResponse.setVisibility(View.INVISIBLE);
            textToSpeech = new TextToSpeech(activity, new TextToSpeech.OnInitListener() {
                @Override
                public void onInit(int i) {
                    if (i == TextToSpeech.SUCCESS) {
                        speakMethod(chattingModel.getAiResponseText());
                        Toast.makeText(context, "playing audio", Toast.LENGTH_SHORT).show();
                    }

                }
            });


        });

        holder.binding.pauseResponse.setOnClickListener(v -> {
            holder.binding.speakResponse.setVisibility(View.VISIBLE);
            holder.binding.pauseResponse.setVisibility(View.INVISIBLE);
            textToSpeech.stop();
            Toast.makeText(context, "audio stopped", Toast.LENGTH_SHORT).show();
        });

        // deleting chat
        holder.binding.deleteIcon.setOnClickListener(v -> {

            String responseAI = holder.binding.aiResponseText.getText().toString();

            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            builder.setTitle("Confirmation");
            builder.setMessage("Are you sure you want to delete this?");

            builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface dialog, int which) {
                    // User clicked "Yes" button, do something here
                    // ...
                    try {
                        DBHelper dbHelper = new DBHelper(context);
                        if(dbHelper.deleteChat(chattingModel.getChattingNumber())>0){
                            Toast.makeText(context, "Message Deleted", Toast.LENGTH_SHORT).show();
                            arrayList.remove(position);
                            notifyDataSetChanged();
                        } else{
                            Toast.makeText(context, "Some error occurred", Toast.LENGTH_SHORT).show();
                        }

                    } catch (Exception e) {
                        e.getStackTrace();
                    }
                }
            });

            builder.setNegativeButton("No", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    // User clicked "No" button, do something here
                    // ...
                    dialog.dismiss();
                }
            });

            builder.create().show();

        });

    }

    @Override
    public int getItemCount() {
        return arrayList.size();
    }

    public class viewHolder extends RecyclerView.ViewHolder {

        ChattingSampleBinding binding;

        public viewHolder(@NonNull View itemView) {
            super(itemView);

            binding = ChattingSampleBinding.bind(itemView);
        }
    }

    private void speakMethod(String message) {
        textToSpeech.setLanguage(Locale.UK);
        textToSpeech.speak(message, TextToSpeech.QUEUE_FLUSH, null);
    }
}
