# Aurora Store privacy notice

Updated 2026-12-15

Google Play requests may include network address, locale, device profile, search terms, requested packages, and installed package names and versions for update checks. Review the filters in update settings to limit the packages checked.

Personal login uses a Google web page or an account provider such as microG. The app processes the resulting tokens. It encrypts stored session tokens and session JSON with an Android Keystore key. Account identifiers, display information, preferences and app history remain in local app storage. Removing a local account does not revoke sessions on other services.

Anonymous login sends a bundled device template to the selected token dispenser. The default dispenser is operated by Aurora OSS. The dispenser can see the network address and app version. Google Play still receives a device profile for compatible app delivery. Anonymity is not guaranteed.

App details can trigger package-specific requests to Aurora OSS or Plexus for tracker and compatibility reports. External sites and account providers have their own policies. Questions and issues can be submitted on [GitHub](https://github.com/CatStack-pixe/AuroraStore/issues). Do not post credentials or sensitive logs.
