import 'package:flutter/material.dart';
import 'package:fluttertoast/fluttertoast.dart';
import 'contact.dart';

class AddContactPage extends StatefulWidget {
  const AddContactPage({super.key});

  @override
  State<AddContactPage> createState() => _AddContactPageState();
}

class _AddContactPageState extends State<AddContactPage> {
  final TextEditingController _nameController = TextEditingController();
  final TextEditingController _phoneController = TextEditingController();

  // Function to save the contact and send it back to the list
  void _save() {
    String name = _nameController.text.trim();
    String phone = _phoneController.text.trim();
    if (name.isEmpty || phone.isEmpty) {
      Fluttertoast.showToast(
        msg: 'Please enter the name and phone', // The message
        toastLength: Toast.LENGTH_SHORT, // Duration of the toast
        gravity: ToastGravity.CENTER, // Position of the toast
      );
      return;
    }
    Navigator.pop(context, Contact(name: name, phone: phone)); // return the new contact
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Add Contact'),
        backgroundColor: const Color(0xFF6366F1),
        foregroundColor: Colors.white,
      ),
      body: Padding(
        padding: const EdgeInsets.all(16.0),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            TextField(
              controller: _nameController,
              keyboardType: TextInputType.text,
              decoration: const InputDecoration(
                border: OutlineInputBorder(),
                labelText: 'Name',
              ),
            ),
            const SizedBox(height: 16),
            TextField(
              controller: _phoneController,
              keyboardType: TextInputType.number,
              decoration: const InputDecoration(
                border: OutlineInputBorder(),
                labelText: 'Phone',
              ),
            ),
            const SizedBox(height: 16),
            ElevatedButton(onPressed: _save, child: const Text('Save')),
          ],
        ),
      ),
    );
  }
}
