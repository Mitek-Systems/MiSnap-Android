# MiSnap SDK v5.14.0 Download Sizes

The following tables provide the APK download size for various SDK configurations. These values represent
the maximum size increase, however due to potential shared dependencies the actual increase in size may
be lower. To avoid bundling redundant architectures, see [the FAQ](../README.md#how-can-i-reduce-the-size-of-my-application).
All sizes are in MiB.

### **Common Integration Sizes**
These sizes include the UI and represent an "out of the box" integration.
<!-- USECASE_SIZE_TABLE_START -->
| Use Case                         | armeabi_v7a | arm64_v8a | All Arm ABIs | x86   | x86_64 | All x86 ABIs | All ABIs | 
| :------------------------------- | ----------: | --------: | -----------: | ----: | -----: | -----------: | -------: |
| Document                         | 6.78        | 7.0       | 8.24         | 7.09  | 7.08   | 8.63         | 11.33    | 
| Document and Barcode             | 7.89        | 8.24      | 10.56        | 8.44  | 8.4    | 11.27        | 16.27    | 
| Document and Biometric           | 14.2        | 15.02     | 19.27        | 15.53 | 15.49  | 21.06        | 30.38    | 
| Document, Barcode, and Biometric | 15.3        | 16.26     | 21.58        | 16.87 | 16.79  | 23.69        | 35.3     | 
| Document, Biometric, and NFC     | 18.87       | 20.06     | 26.26        | 20.5  | 20.39  | 28.22        | 41.8     | 
| Digital Identity                 | 4.84        | 4.92      | 5.45         | 4.98  | 4.96   | 5.63         | 6.77     | 
| Document Classification          | 13.69       | 15.1      | 21.5         | 15.28 | 15.07  | 23.05        | 37.25    | 
<!-- USECASE_SIZE_TABLE_END -->

### **Feature Sizes**
UI size listed separately from other features.
<!-- SCIENCE_SIZE_TABLE_START -->
| Feature          | armeabi_v7a | arm64_v8a | All Arm ABIs | x86   | x86_64 | All x86 ABIs | All ABIs | 
| :--------------- | ----------: | --------: | -----------: | ----: | -----: | -----------: | -------: |
| Document         | 4.4         | 4.62      | 5.86         | 4.71  | 4.69   | 6.25         | 8.95     | 
| Barcode          | 4.9         | 5.16      | 6.9          | 5.33  | 5.27   | 7.44         | 11.19    | 
| Face             | 10.5        | 11.14     | 14.5         | 11.59 | 11.54  | 16.0         | 23.36    | 
| Voice            | 3.23        | 3.37      | 4.15         | 3.46  | 3.42   | 4.44         | 6.14     | 
| Classifier       | 11.4        | 12.81     | 19.21        | 12.99 | 12.78  | 20.76        | 34.96    | 
| NFC              | 5.23        | 5.32      | 5.93         | 5.41  | 5.38   | 6.16         | 7.46     | 
| Combined NFC     | 8.99        | 9.57      | 12.76        | 9.6   | 9.52   | 13.32        | 20.29    | 
| Digital Identity | 1.51        | 1.59      | 2.12         | 1.65  | 1.62   | 2.3          | 3.44     | 
| Workflow (UI)    | 4.72        | 4.79      | 5.26         | 4.85  | 4.83   | 5.42         | 6.41     | 
<!-- SCIENCE_SIZE_TABLE_END -->