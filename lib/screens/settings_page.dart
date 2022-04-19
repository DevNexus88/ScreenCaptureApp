import 'package:captureapp/utils/app_constants.dart';
import 'package:captureapp/utils/local_storage.dart';
import 'package:flutter/material.dart';

import '../utils/my_channel.dart';

class SettingsPage extends StatefulWidget {
  const SettingsPage({Key? key}) : super(key: key);

  @override
  State<SettingsPage> createState() => _SettingsPageState();
}

class _SettingsPageState extends State<SettingsPage> {
  int _zoomScale = 1;
  int _shakeType = AppConstants.shakeTypeVertical;
  @override
  void initState() {
    _init();
    super.initState();
  }

  _init() async {
    _zoomScale = await LocalStorage.getZoomScale();
    _shakeType = await LocalStorage.getShakeType();

    setState(() {});
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        leading: IconButton(
          onPressed: () {
            Navigator.pop(context);
          },
          icon: const Icon(Icons.arrow_back),
        ),
        title: Text("Settings"),
        centerTitle: true,
      ),
      body: Padding(
        padding: const EdgeInsets.all(20),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            const SizedBox(
              height: 30,
            ),
            const Text(
              "Zoom",
              style: TextStyle(fontSize: 20, fontWeight: FontWeight.w600),
            ),
            const SizedBox(
              height: 10,
            ),
            Row(
              mainAxisAlignment: MainAxisAlignment.spaceBetween,
              children: [
                Text(
                  "1x",
                  style: TextStyle(fontSize: 16),
                ),
                Text(
                  "4x",
                  style: TextStyle(fontSize: 16),
                )
              ],
            ),
            Slider(
                min: 1,
                max: 4,
                value: _zoomScale.toDouble(),
                // divisions: 1,

                onChanged: (value) async {
                  setState(() {
                    _zoomScale = value.toInt();
                  });
                  await LocalStorage.setZoomScale(value.toInt());
                  await MyChannel.setImageScale(value.toInt());
                }),
            const SizedBox(
              height: 30,
            ),
            // const Text(
            //   "Shake Type",
            //   style: TextStyle(fontSize: 20, fontWeight: FontWeight.w600),
            // ),
            // const SizedBox(
            //   height: 10,
            // ),
            // Container(
            //   padding: EdgeInsets.symmetric(horizontal: 10, vertical: 6),
            //   decoration: BoxDecoration(
            //       border: Border.all(color: Colors.black),
            //       borderRadius: BorderRadius.circular(10)),
            //   child: DropdownButton<int>(
            //       value: _shakeType,
            //       isExpanded: true,
            //       items: const [
            //         DropdownMenuItem(
            //           value: AppConstants.shakeTypeVertical,
            //           child: Text(
            //             "Vertical",
            //             style: TextStyle(
            //               fontSize: 18,
            //             ),
            //           ),
            //         ),
            //         DropdownMenuItem(
            //           value: AppConstants.shakeTypeHorizontal,
            //           child: Text(
            //             "Horizontal",
            //             style: TextStyle(
            //               fontSize: 18,
            //             ),
            //           ),
            //         ),
            //       ],
            //       icon: const Icon(Icons.arrow_downward),
            //       elevation: 16,
            //       style: const TextStyle(color: Colors.black, fontSize: 18),
            //       onChanged: (value) async {
            //         if (value != null) {
            //           setState(() {
            //             _shakeType = value;
            //           });
            //           await LocalStorage.setShakeType(value);
            //         }
            //       }),
            // )
          ],
        ),
      ),
    );
  }
}
