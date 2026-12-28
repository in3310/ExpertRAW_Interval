.class public final Ltrail/LosslessPreference;
.super Landroidx/preference/SwitchPreference;
.implements Landroid/widget/CompoundButton$OnCheckedChangeListener;

.method public constructor <init>(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)V
    .locals 1
    invoke-direct {p0, p1}, Landroidx/preference/SwitchPreference;-><init>(Landroid/content/Context;)V
    const/4 v0, 0x0
    invoke-virtual {p0, v0}, Landroidx/preference/Preference;->setPersistent(Z)V
    invoke-virtual {p0, v0}, Landroidx/preference/Preference;->setIconSpaceReserved(Z)V
    invoke-virtual {p0, p2}, Landroidx/preference/Preference;->setKey(Ljava/lang/String;)V
    invoke-virtual {p0, p3}, Landroidx/preference/Preference;->setTitle(Ljava/lang/CharSequence;)V
    # Same row layout as CameraSwitchPreference in 5.0.02.17.
    const v0, 0x7f0d00de
    invoke-virtual {p0, v0}, Landroidx/preference/Preference;->setLayoutResource(I)V
    invoke-static {p1, p2}, Ltrail/Interval;->rawEnabled(Landroid/content/Context;Ljava/lang/String;)Z
    move-result v0
    invoke-virtual {p0, v0}, Landroidx/preference/TwoStatePreference;->setChecked(Z)V
    return-void
.end method

# Use the stock SwitchCompat without registering a Samsung analytics event.
.method public onBindViewHolder(Landroidx/preference/PreferenceViewHolder;)V
    .locals 2
    invoke-super {p0, p1}, Landroidx/preference/SwitchPreference;->onBindViewHolder(Landroidx/preference/PreferenceViewHolder;)V
    const v0, 0x7f0a0557
    invoke-virtual {p1, v0}, Landroidx/preference/PreferenceViewHolder;->findViewById(I)Landroid/view/View;
    move-result-object v0
    check-cast v0, Landroidx/appcompat/widget/SwitchCompat;
    const/4 v1, 0x0
    invoke-virtual {v0, v1}, Landroid/widget/CompoundButton;->setOnCheckedChangeListener(Landroid/widget/CompoundButton$OnCheckedChangeListener;)V
    invoke-virtual {p0}, Landroidx/preference/TwoStatePreference;->isChecked()Z
    move-result v1
    invoke-virtual {v0, v1}, Landroidx/appcompat/widget/SwitchCompat;->setChecked(Z)V
    invoke-virtual {p0}, Landroidx/preference/Preference;->getTitle()Ljava/lang/CharSequence;
    move-result-object v1
    invoke-virtual {v0, v1}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V
    invoke-virtual {v0, p0}, Landroid/widget/CompoundButton;->setOnCheckedChangeListener(Landroid/widget/CompoundButton$OnCheckedChangeListener;)V
    return-void
.end method

.method public onCheckedChanged(Landroid/widget/CompoundButton;Z)V
    .locals 1
    invoke-static {p2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
    move-result-object v0
    invoke-virtual {p0, v0}, Ltrail/LosslessPreference;->callChangeListener(Ljava/lang/Object;)Z
    invoke-virtual {p0, p2}, Landroidx/preference/TwoStatePreference;->setChecked(Z)V
    return-void
.end method

# The stock fragment replaces change listeners for every item in Pictures.
# Handle both row clicks and switch taps without passing a foreign setting key.
.method public callChangeListener(Ljava/lang/Object;)Z
    .locals 2
    invoke-virtual {p0}, Landroidx/preference/Preference;->getKey()Ljava/lang/String;
    move-result-object v1
    invoke-virtual {p0}, Landroidx/preference/Preference;->getContext()Landroid/content/Context;
    move-result-object v0
    check-cast p1, Ljava/lang/Boolean;
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z
    move-result p1
    invoke-static {v0, v1, p1}, Ltrail/Interval;->setRawEnabled(Landroid/content/Context;Ljava/lang/String;Z)V
    const/4 v0, 0x1
    return v0
.end method

.method public static add(Landroidx/preference/PreferenceScreen;)V
    .locals 3
    if-eqz p0, :done
    const-string v0, "pictures"
    invoke-virtual {p0, v0}, Landroidx/preference/PreferenceGroup;->findPreference(Ljava/lang/CharSequence;)Landroidx/preference/Preference;
    move-result-object v0
    instance-of p0, v0, Landroidx/preference/PreferenceGroup;
    if-eqz p0, :done
    check-cast v0, Landroidx/preference/PreferenceGroup;
    # Keep the first visible Pictures item, then insert all three RAW settings.
    invoke-virtual {v0}, Landroidx/preference/PreferenceGroup;->getPreferenceCount()I
    move-result p0
    if-eqz p0, :order
    const/4 p0, 0x0
    invoke-virtual {v0, p0}, Landroidx/preference/PreferenceGroup;->getPreference(I)Landroidx/preference/Preference;
    move-result-object v2
    const/4 p0, -0x4
    invoke-virtual {v2, p0}, Landroidx/preference/Preference;->setOrder(I)V
    :order
    const/4 v1, 0x0
    :loop
    invoke-static {v0, v1}, Ltrail/LosslessPreference;->insert(Landroidx/preference/PreferenceGroup;I)V
    add-int/lit8 v1, v1, 0x1
    const/4 v2, 0x3
    if-lt v1, v2, :loop
    :done
    return-void
.end method

.method private static insert(Landroidx/preference/PreferenceGroup;I)V
    .locals 4
    invoke-virtual {p0}, Landroidx/preference/Preference;->getContext()Landroid/content/Context;
    move-result-object v0
    invoke-static {p1}, Ltrail/Interval;->rawKey(I)Ljava/lang/String;
    move-result-object v1
    invoke-static {p1}, Ltrail/Interval;->rawTitle(I)Ljava/lang/String;
    move-result-object v2
    new-instance v3, Ltrail/LosslessPreference;
    invoke-direct {v3, v0, v1, v2}, Ltrail/LosslessPreference;-><init>(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)V
    add-int/lit8 p1, p1, -0x3
    invoke-virtual {v3, p1}, Landroidx/preference/Preference;->setOrder(I)V
    invoke-virtual {p0, v3}, Landroidx/preference/PreferenceGroup;->addPreference(Landroidx/preference/Preference;)Z
    return-void
.end method
