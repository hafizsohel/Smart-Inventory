package com.example.smartinventory;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.example.smartinventory.databinding.BottomSheetAddBinding;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

public class AddProductBottomSheet extends BottomSheetDialogFragment {
    BottomSheetAddBinding binding;
    DatabaseHelper dbHelper;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        binding = BottomSheetAddBinding.inflate(getLayoutInflater());
        dbHelper = new DatabaseHelper(getContext());

        binding.btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
            saveProducts();
            }
        });


        return binding.getRoot();
    }
    public void saveProducts(){
        String name = binding.etName.getText().toString();
        String quantity = binding.etQty.getText().toString();
        String price = binding.etPrice.getText().toString();

        dbHelper.insertProducts(name, quantity, price);
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).loadData();
            }
            Toast.makeText(getContext(), "Product Added!!", Toast.LENGTH_SHORT).show();
            dismiss();
        }
    }
