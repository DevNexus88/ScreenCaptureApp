import 'dart:io';
import 'dart:ui';

import 'package:captureapp/screens/image_view.dart';
import 'package:captureapp/screens/settings_page.dart';
import 'package:captureapp/utils/local_storage.dart';
import 'package:captureapp/utils/my_channel.dart';
import 'package:flutter/cupertino.dart';
import 'package:flutter/material.dart';
import 'package:permission_handler/permission_handler.dart';

class HomePage extends StatefulWidget {
  const HomePage({Key? key}) : super(key: key);

  @override
  State<HomePage> createState() => _HomePageState();
}

class _HomePageState extends State<HomePage> {
  bool isOn = false;
  _onToggle(bool value) async {
    setState(() {
      isOn = value;
    });
    if (isOn) {
      await MyChannel.turnOnAutoCapture();
    } else {
      await MyChannel.turnOffAutoCapture();
    }
    await MyChannel.checkServiceIsRunning();
  }

  @override
  void initState() {
    _init();
    super.initState();
  }

  _init() async {
    bool isRunning = await MyChannel.checkServiceIsRunning();
    setState(() {
      isOn = isRunning;
    });
    await Permission.storage.request();

    final dir = Directory("/storage/emulated/0/DCIM/Screenshots");
    if (dir.existsSync() == false) {
      await dir.create(recursive: true);
    }
    final imageScale = await LocalStorage.getZoomScale();
    await MyChannel.setImageScale(imageScale);
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      // floatingActionButton: FloatingActionButton(onPressed: () async {
      //   Navigator.push(context, MaterialPageRoute(builder: (_) => ImageView()));
      // }),
      body: SafeArea(
        child: Column(
          // mainAxisAlignment: MainAxisAlignment.center,
          crossAxisAlignment: CrossAxisAlignment.center,
          children: [
            Container(
              decoration: BoxDecoration(
                color: Colors.blue,
                borderRadius: BorderRadius.circular(15),
              ),
              height: 80,
              child: Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  Container(
                    width: 40,
                  ),
                  const Align(
                    alignment: Alignment.center,
                    child: Text(
                      "AD",
                      style: TextStyle(
                        fontSize: 16,
                      ),
                    ),
                  ),
                  IconButton(
                    onPressed: () {
                      Navigator.push(
                          context,
                          MaterialPageRoute(
                              builder: (_) => const SettingsPage()));
                    },
                    icon: const Icon(
                      Icons.settings,
                      color: Colors.white,
                    ),
                  )
                ],
              ),
            ),
            const SizedBox(
              height: 100,
            ),
            const Text(
              "Auto Capture",
              style: TextStyle(
                  fontSize: 35,
                  fontWeight: FontWeight.w500,
                  color: Colors.orange),
            ),
            const SizedBox(
              height: 40,
            ),
            Transform.scale(
              scale: 1.5,
              child: CupertinoSwitch(
                  value: isOn,
                  activeColor: Colors.orange,
                  onChanged: _onToggle),
            ),
            const SizedBox(
              height: 80,
            ),
            // const Text(
            //   "External Camera",
            //   style: TextStyle(
            //       fontSize: 35,
            //       fontWeight: FontWeight.w500,
            //       color: Colors.orange),
            // ),
            // const SizedBox(
            //   height: 40,
            // ),
            // InkWell(
            //   onTap: () {},
            //   child: Container(
            //     padding:
            //         const EdgeInsets.symmetric(horizontal: 30, vertical: 15),
            //     decoration: BoxDecoration(
            //       borderRadius: BorderRadius.circular(1000),
            //       color: Colors.orange,
            //     ),
            //     child: const Text(
            //       "Connect",
            //       style: TextStyle(fontSize: 20, color: Colors.white),
            //     ),
            //   ),
            // )
          ],
        ),
      ),
    );
  }
}
